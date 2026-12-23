package com.javatalentnetwork.hrleave.service;

import com.javatalentnetwork.hrleave.domain.LeaveBalance;
import com.javatalentnetwork.hrleave.domain.LeaveType;
import com.javatalentnetwork.hrleave.repository.LeaveBalanceRepository;
import com.javatalentnetwork.hrleave.repository.UserAccountRepository;
import com.javatalentnetwork.hrleave.web.error.ConflictException;
import com.javatalentnetwork.hrleave.web.error.NotFoundException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final UserAccountRepository userAccountRepository;
    private final AuditService auditService;

    public LeaveBalanceService(LeaveBalanceRepository leaveBalanceRepository,
                               UserAccountRepository userAccountRepository,
                               AuditService auditService) {
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.userAccountRepository = userAccountRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<LeaveBalance> balancesForUser(Long userId, int year) {
        if (!userAccountRepository.existsById(userId)) {
            throw new NotFoundException("User not found: " + userId);
        }
        return leaveBalanceRepository.findByUserIdAndCalendarYear(userId, year);
    }

    @Transactional
    public LeaveBalance applyBatchRow(Long userId, LeaveType leaveType, int year, BigDecimal days) {
        if (!userAccountRepository.existsById(userId)) {
            throw new NotFoundException("User not found: " + userId);
        }
        LeaveBalance balance = leaveBalanceRepository
                .findByUserIdAndLeaveTypeAndCalendarYear(userId, leaveType, year)
                .orElseGet(() -> new LeaveBalance(userId, leaveType, year, days));
        balance = leaveBalanceRepository.save(balance);
        return balance;
    }

    @Transactional
    public List<LeaveBalance> uploadBalances(List<BalanceRow> rows, int year, Long actorId) {
        List<LeaveBalance> saved = new ArrayList<>();
        for (BalanceRow row : rows) {
            LeaveBalance balance = leaveBalanceRepository
                    .findByUserIdAndLeaveTypeAndCalendarYear(row.getUserId(), row.getLeaveType(), year)
                    .orElseGet(() -> new LeaveBalance(row.getUserId(), row.getLeaveType(), year, row.getDays()));
            balance.replaceEntitlement(row.getDays());
            saved.add(leaveBalanceRepository.save(balance));
        }
        auditService.record("LeaveBalance", 0L, "BATCH_UPLOAD", actorId,
                "rows=" + rows.size() + ", year=" + year);
        return saved;
    }

    @Transactional(readOnly = true)
    public void assertSufficientBalance(Long userId, LeaveType leaveType, int year, BigDecimal days) {
        if (leaveType == LeaveType.UNPAID) {
            return;
        }
        LeaveBalance balance = leaveBalanceRepository
                .findByUserIdAndLeaveTypeAndCalendarYear(userId, leaveType, year)
                .orElseThrow(() -> new ConflictException("No leave balance for " + leaveType + " in " + year));
        if (balance.getDaysRemaining().compareTo(days) < 0) {
            throw new ConflictException("Insufficient " + leaveType + " balance");
        }
    }

    @Transactional
    public void deductApprovedLeave(Long userId, LeaveType leaveType, int year, BigDecimal days) {
        if (leaveType == LeaveType.UNPAID) {
            return;
        }
        LeaveBalance balance = leaveBalanceRepository
                .findByUserIdAndLeaveTypeAndCalendarYear(userId, leaveType, year)
                .orElseThrow(() -> new ConflictException("No leave balance for deduction"));
        balance.deduct(days);
        if (balance.getDaysRemaining().compareTo(BigDecimal.ZERO) < 0) {
            throw new ConflictException("Balance went negative after deduction");
        }
        leaveBalanceRepository.save(balance);
    }

    public static class BalanceRow {
        private final Long userId;
        private final LeaveType leaveType;
        private final BigDecimal days;

        public BalanceRow(Long userId, LeaveType leaveType, BigDecimal days) {
            this.userId = userId;
            this.leaveType = leaveType;
            this.days = days;
        }

        public Long getUserId() {
            return userId;
        }

        public LeaveType getLeaveType() {
            return leaveType;
        }

        public BigDecimal getDays() {
            return days;
        }
    }
}