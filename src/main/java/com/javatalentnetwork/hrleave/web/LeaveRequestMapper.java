package com.javatalentnetwork.hrleave.web;

import com.javatalentnetwork.hrleave.domain.LeaveRequest;
import com.javatalentnetwork.hrleave.web.dto.LeaveRequestResponse;

public final class LeaveRequestMapper {

    private LeaveRequestMapper() {
    }

    public static LeaveRequestResponse toResponse(LeaveRequest request) {
        String employeeName = request.getEmployee() != null ? request.getEmployee().getDisplayName() : null;
        return new LeaveRequestResponse(
                request.getId(),
                request.getEmployeeId(),
                employeeName,
                request.getLeaveType(),
                request.getStartDate(),
                request.getEndDate(),
                request.getRequestedDays(),
                request.getReason(),
                request.getStatus(),
                request.getCreatedAt()
        );
    }
}