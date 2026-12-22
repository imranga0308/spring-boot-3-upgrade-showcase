package com.javatalentnetwork.hrleave.service;

import com.javatalentnetwork.hrleave.domain.ApprovalDecision;
import com.javatalentnetwork.hrleave.domain.ApprovalStep;
import com.javatalentnetwork.hrleave.domain.LeaveRequest;
import com.javatalentnetwork.hrleave.domain.LeaveRequestStatus;
import com.javatalentnetwork.hrleave.domain.LeaveType;
import com.javatalentnetwork.hrleave.domain.Role;
import com.javatalentnetwork.hrleave.domain.UserAccount;
import com.javatalentnetwork.hrleave.repository.LeaveRequestRepository;
import com.javatalentnetwork.hrleave.repository.UserAccountRepository;
import com.javatalentnetwork.hrleave.web.error.ConflictException;
import com.javatalentnetwork.hrleave.web.error.ForbiddenException;
import com.javatalentnetwork.hrleave.web.error.NotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveWorkflowService {

    private static final BigDecimal HR_REVIEW_THRESHOLD_DAYS = new BigDecimal("5.0");
    private static final List<LeaveRequestStatus> OVERLAP_IGNORED = List.of(
            LeaveRequestStatus.DRAFT,
            LeaveRequestStatus.REJECTED,
            LeaveRequestStatus.CANCELLED);

    private final LeaveRequestRepository leaveRequestRepository;
    private final UserAccountRepository userAccountRepository;
    private final LeaveBalanceService leaveBalanceService;
    private final AuditService auditService;

    public LeaveWorkflowService(LeaveRequestRepository leaveRequestRepository,
                                UserAccountRepository userAccountRepository,
                                LeaveBalanceService leaveBalanceService,
                                AuditService auditService) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.userAccountRepository = userAccountRepository;
        this.leaveBalanceService = leaveBalanceService;
        this.auditService = auditService;
    }

    @Transactional
    public LeaveRequest createDraft(Long employeeId, LeaveType leaveType, LocalDate startDate, LocalDate endDate,
                                    String reason) {
        validateDateRange(startDate, endDate);
        BigDecimal days = businessDaysBetween(startDate, endDate);
        LeaveRequest request = new LeaveRequest(employeeId, leaveType, startDate, endDate, days, reason);
        LeaveRequest saved = leaveRequestRepository.save(request);
        auditService.record("LeaveRequest", saved.getId(), "CREATED", employeeId,
                leaveType + " " + startDate + ".." + endDate);
        return saved;
    }

    @Transactional
    public LeaveRequest submit(Long requestId, Long actorId) {
        LeaveRequest request = loadRequest(requestId);
        if (!request.getEmployeeId().equals(actorId)) {
            throw new ForbiddenException("Only the employee can submit this request");
        }
        if (request.getStatus() != LeaveRequestStatus.DRAFT) {
            throw new ConflictException("Only draft requests can be submitted");
        }
        if (!leaveRequestRepository.findOverlapping(request.getEmployeeId(), request.getStartDate(),
                request.getEndDate(), OVERLAP_IGNORED).isEmpty()) {
            throw new ConflictException("Dates overlap an existing active request");
        }
        int year = request.getStartDate().getYear();
        leaveBalanceService.assertSufficientBalance(request.getEmployeeId(), request.getLeaveType(), year,
                request.getRequestedDays());

        UserAccount employee = userAccountRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new NotFoundException("Employee not found"));
        if (employee.getManagerId() == null) {
            throw new ConflictException("Employee has no assigned manager");
        }

        request.setStatus(LeaveRequestStatus.PENDING_MANAGER);
        request.addApprovalStep(new ApprovalStep(1, employee.getManagerId()));
        LeaveRequest saved = leaveRequestRepository.save(request);
        auditService.record("LeaveRequest", saved.getId(), "SUBMITTED", actorId, "pending manager approval");
        return leaveRequestRepository.findWithEmployeeById(saved.getId()).orElse(saved);
    }

    @Transactional
    public LeaveRequest managerDecision(Long requestId, Long managerId, boolean approved, String comment) {
        LeaveRequest request = loadRequest(requestId);
        if (request.getStatus() != LeaveRequestStatus.PENDING_MANAGER) {
            throw new ConflictException("Request is not waiting on a manager");
        }
        ApprovalStep step = pendingStepForApprover(request, managerId);
        if (approved) {
            step.resolve(ApprovalDecision.APPROVED, comment);
            if (requiresHrReview(request)) {
                Long hrApprover = pickHrAdminId();
                request.setStatus(LeaveRequestStatus.PENDING_HR);
                request.addApprovalStep(new ApprovalStep(step.getStepOrder() + 1, hrApprover));
                auditService.record("LeaveRequest", request.getId(), "MANAGER_APPROVED", managerId,
                        "routed to HR");
            } else {
                finalizeApproval(request, managerId);
            }
        } else {
            step.resolve(ApprovalDecision.REJECTED, comment);
            request.setStatus(LeaveRequestStatus.REJECTED);
            auditService.record("LeaveRequest", request.getId(), "MANAGER_REJECTED", managerId, comment);
        }
        LeaveRequest saved = leaveRequestRepository.save(request);
        return leaveRequestRepository.findWithEmployeeById(saved.getId()).orElse(saved);
    }

    @Transactional
    public LeaveRequest hrDecision(Long requestId, Long hrId, boolean approved, String comment) {
        LeaveRequest request = loadRequest(requestId);
        if (request.getStatus() != LeaveRequestStatus.PENDING_HR) {
            throw new ConflictException("Request is not waiting on HR");
        }
        ApprovalStep step = pendingStepForApprover(request, hrId);
        if (approved) {
            step.resolve(ApprovalDecision.APPROVED, comment);
            finalizeApproval(request, hrId);
        } else {
            step.resolve(ApprovalDecision.REJECTED, comment);
            request.setStatus(LeaveRequestStatus.REJECTED);
            auditService.record("LeaveRequest", request.getId(), "HR_REJECTED", hrId, comment);
        }
        LeaveRequest saved = leaveRequestRepository.save(request);
        return leaveRequestRepository.findWithEmployeeById(saved.getId()).orElse(saved);
    }

    @Transactional(readOnly = true)
    public LeaveRequest get(Long id) {
        return loadRequest(id);
    }

    @Transactional(readOnly = true)
    public Page<LeaveRequest> list(Pageable pageable, LeaveRequestStatus status, Long employeeId) {
        if (employeeId != null) {
            return leaveRequestRepository.findByEmployeeId(employeeId, pageable);
        }
        if (status != null) {
            return leaveRequestRepository.findByStatus(status, pageable);
        }
        return leaveRequestRepository.findAllForListing(pageable);
    }

    private void finalizeApproval(LeaveRequest request, Long actorId) {
        request.setStatus(LeaveRequestStatus.APPROVED);
        int year = request.getStartDate().getYear();
        leaveBalanceService.deductApprovedLeave(request.getEmployeeId(), request.getLeaveType(), year,
                request.getRequestedDays());
        auditService.record("LeaveRequest", request.getId(), "APPROVED", actorId,
                "deducted " + request.getRequestedDays() + " days");
    }

    private boolean requiresHrReview(LeaveRequest request) {
        return switch (request.getLeaveType()) {
            case SICK -> true;
            case ANNUAL, UNPAID -> request.getRequestedDays().compareTo(HR_REVIEW_THRESHOLD_DAYS) > 0;
        };
    }

    private ApprovalStep pendingStepForApprover(LeaveRequest request, Long approverId) {
        return request.getApprovalSteps().stream()
                .filter(step -> step.getDecision() == ApprovalDecision.PENDING)
                .filter(step -> step.getApproverId().equals(approverId))
                .min(Comparator.comparingInt(ApprovalStep::getStepOrder))
                .orElseThrow(() -> new ForbiddenException("No pending step for this approver"));
    }

    private Long pickHrAdminId() {
        List<UserAccount> hrUsers = userAccountRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.HR_ADMIN)
                .collect(Collectors.toList());
        if (hrUsers.isEmpty()) {
            throw new ConflictException("No HR admin configured");
        }
        return hrUsers.get(0).getId();
    }

    private LeaveRequest loadRequest(Long id) {
        return leaveRequestRepository.findWithEmployeeById(id)
                .orElseThrow(() -> new NotFoundException("Leave request not found: " + id));
    }

    private static void validateDateRange(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new ConflictException("endDate must be on or after startDate");
        }
    }

    static BigDecimal businessDaysBetween(LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        return BigDecimal.valueOf(days);
    }
}