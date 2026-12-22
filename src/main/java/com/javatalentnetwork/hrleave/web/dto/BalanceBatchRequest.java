package com.javatalentnetwork.hrleave.web.dto;

import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

public class BalanceBatchRequest {

    @NotNull
    private Integer calendarYear;

    @NotEmpty
    @Valid
    private List<BalanceBatchRow> rows;

    public Integer getCalendarYear() {
        return calendarYear;
    }

    public void setCalendarYear(Integer calendarYear) {
        this.calendarYear = calendarYear;
    }

    public List<BalanceBatchRow> getRows() {
        return rows;
    }

    public void setRows(List<BalanceBatchRow> rows) {
        this.rows = rows;
    }
}