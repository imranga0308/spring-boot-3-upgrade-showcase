package com.javatalentnetwork.hrleave.web.dto;

import com.javatalentnetwork.hrleave.domain.LeaveType;
import java.math.BigDecimal;

public class LeaveBalanceResponse {

    private final Long userId;
    private final LeaveType leaveType;
    private final int calendarYear;
    private final BigDecimal daysRemaining;

    public LeaveBalanceResponse(Long userId, LeaveType leaveType, int calendarYear, BigDecimal daysRemaining) {
        this.userId = userId;
        this.leaveType = leaveType;
        this.calendarYear = calendarYear;
        this.daysRemaining = daysRemaining;
    }

    public Long getUserId() {
        return userId;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public int getCalendarYear() {
        return calendarYear;
    }

    public BigDecimal getDaysRemaining() {
        return daysRemaining;
    }
}