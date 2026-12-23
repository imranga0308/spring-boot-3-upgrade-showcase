package com.javatalentnetwork.hrleave.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApprovalDecisionRequest(
        @NotNull Boolean approved,
        @Size(max = 500) String comment
) {
}
