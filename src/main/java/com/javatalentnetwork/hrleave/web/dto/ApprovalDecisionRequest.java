package com.javatalentnetwork.hrleave.web.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class ApprovalDecisionRequest {

    @NotNull
    private Boolean approved;

    @Size(max = 500)
    private String comment;

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}