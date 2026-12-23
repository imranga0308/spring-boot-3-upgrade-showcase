package com.javatalentnetwork.hrleave.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record BalanceBatchRequest(
        @NotNull Integer calendarYear,
        @NotEmpty @Valid List<BalanceBatchRow> rows
) {
}
