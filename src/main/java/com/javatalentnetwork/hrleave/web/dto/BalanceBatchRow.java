package com.javatalentnetwork.hrleave.web.dto;

import com.javatalentnetwork.hrleave.domain.LeaveType;
import java.math.BigDecimal;
import javax.validation.constraints.NotNull;

public class BalanceBatchRow {

    @NotNull
    private Long userId;

    @NotNull
    private LeaveType leaveType;

    @NotNull
    private BigDecimal days;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(LeaveType leaveType) {
        this.leaveType = leaveType;
    }

    public BigDecimal getDays() {
        return days;
    }

    public void setDays(BigDecimal days) {
        this.days = days;
    }
}