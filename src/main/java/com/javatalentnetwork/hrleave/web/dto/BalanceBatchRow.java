package com.javatalentnetwork.hrleave.web.dto;

import com.javatalentnetwork.hrleave.domain.LeaveType;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record BalanceBatchRow(
        @NotNull Long userId,
        @NotNull LeaveType leaveType,
        @NotNull BigDecimal days
) {
}
