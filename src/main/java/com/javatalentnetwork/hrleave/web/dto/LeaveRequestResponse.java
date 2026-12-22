package com.javatalentnetwork.hrleave.web.dto;

import com.javatalentnetwork.hrleave.domain.LeaveRequestStatus;
import com.javatalentnetwork.hrleave.domain.LeaveType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class LeaveRequestResponse {

    private final Long id;
    private final Long employeeId;
    private final String employeeName;
    private final LeaveType leaveType;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final BigDecimal requestedDays;
    private final String reason;
    private final LeaveRequestStatus status;
    private final Instant createdAt;

    public LeaveRequestResponse(Long id, Long employeeId, String employeeName, LeaveType leaveType,
                                LocalDate startDate, LocalDate endDate, BigDecimal requestedDays,
                                String reason, LeaveRequestStatus status, Instant createdAt) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.leaveType = leaveType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.requestedDays = requestedDays;
        this.reason = reason;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public BigDecimal getRequestedDays() {
        return requestedDays;
    }

    public String getReason() {
        return reason;
    }

    public LeaveRequestStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}