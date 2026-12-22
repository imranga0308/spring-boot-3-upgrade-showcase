package com.javatalentnetwork.hrleave.web.dto;

import com.javatalentnetwork.hrleave.domain.LeaveType;
import java.math.BigDecimal;

public record LeaveBalanceResponse(
        Long userId,
        LeaveType leaveType,
        int calendarYear,
        BigDecimal daysRemaining
) {
}