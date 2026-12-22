package com.javatalentnetwork.hrleave.web.dto;

import com.javatalentnetwork.hrleave.domain.LeaveRequestStatus;
import com.javatalentnetwork.hrleave.domain.LeaveType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LeaveType leaveType,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal requestedDays,
        String reason,
        LeaveRequestStatus status,
        Instant createdAt
) {
}