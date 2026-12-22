package com.javatalentnetwork.hrleave.web;

import com.javatalentnetwork.hrleave.domain.LeaveRequest;
import com.javatalentnetwork.hrleave.domain.LeaveRequestStatus;
import com.javatalentnetwork.hrleave.security.SecurityUtils;
import com.javatalentnetwork.hrleave.security.UserPrincipal;
import com.javatalentnetwork.hrleave.service.LeaveWorkflowService;
import com.javatalentnetwork.hrleave.web.dto.ApprovalDecisionRequest;
import com.javatalentnetwork.hrleave.web.dto.CreateLeaveRequest;
import com.javatalentnetwork.hrleave.web.dto.LeaveRequestResponse;
import javax.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final LeaveWorkflowService leaveWorkflowService;

    public LeaveRequestController(LeaveWorkflowService leaveWorkflowService) {
        this.leaveWorkflowService = leaveWorkflowService;
    }

    @PostMapping
    public LeaveRequestResponse create(@Valid @RequestBody CreateLeaveRequest body) {
        UserPrincipal user = SecurityUtils.currentUser();
        LeaveRequest created = leaveWorkflowService.createDraft(
                user.getId(), body.getLeaveType(), body.getStartDate(), body.getEndDate(), body.getReason());
        return LeaveRequestMapper.toResponse(created);
    }

    @PostMapping("/{id}/submit")
    public LeaveRequestResponse submit(@PathVariable Long id) {
        UserPrincipal user = SecurityUtils.currentUser();
        return LeaveRequestMapper.toResponse(leaveWorkflowService.submit(id, user.getId()));
    }

    @PostMapping("/{id}/manager-decision")
    public LeaveRequestResponse managerDecision(@PathVariable Long id,
                                                @Valid @RequestBody ApprovalDecisionRequest body) {
        UserPrincipal user = SecurityUtils.currentUser();
        LeaveRequest updated = leaveWorkflowService.managerDecision(
                id, user.getId(), body.getApproved(), body.getComment());
        return LeaveRequestMapper.toResponse(updated);
    }

    @PostMapping("/{id}/hr-decision")
    public LeaveRequestResponse hrDecision(@PathVariable Long id,
                                           @Valid @RequestBody ApprovalDecisionRequest body) {
        UserPrincipal user = SecurityUtils.currentUser();
        LeaveRequest updated = leaveWorkflowService.hrDecision(
                id, user.getId(), body.getApproved(), body.getComment());
        return LeaveRequestMapper.toResponse(updated);
    }

    @GetMapping("/{id}")
    public LeaveRequestResponse get(@PathVariable Long id) {
        return LeaveRequestMapper.toResponse(leaveWorkflowService.get(id));
    }

    @GetMapping
    public Page<LeaveRequestResponse> list(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) LeaveRequestStatus status,
            @RequestParam(required = false) Long employeeId) {
        return leaveWorkflowService.list(pageable, status, employeeId)
                .map(LeaveRequestMapper::toResponse);
    }
}