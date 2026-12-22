package com.javatalentnetwork.hrleave.domain;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "approval_step")
public class ApprovalStep {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "approval_step_seq")
    @SequenceGenerator(name = "approval_step_seq", sequenceName = "approval_step_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leave_request_id", nullable = false)
    private LeaveRequest leaveRequest;

    @Column(name = "step_order", nullable = false)
    private int stepOrder;

    @Column(name = "approver_id", nullable = false)
    private Long approverId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApprovalDecision decision;

    @Column(length = 500)
    private String comment;

    @Column(name = "decided_at")
    private Instant decidedAt;

    protected ApprovalStep() {
    }

    public ApprovalStep(int stepOrder, Long approverId) {
        this.stepOrder = stepOrder;
        this.approverId = approverId;
        this.decision = ApprovalDecision.PENDING;
    }

    void attachTo(LeaveRequest request) {
        this.leaveRequest = request;
    }

    public Long getId() {
        return id;
    }

    public LeaveRequest getLeaveRequest() {
        return leaveRequest;
    }

    public int getStepOrder() {
        return stepOrder;
    }

    public Long getApproverId() {
        return approverId;
    }

    public ApprovalDecision getDecision() {
        return decision;
    }

    public String getComment() {
        return comment;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }

    public void resolve(ApprovalDecision decision, String comment) {
        this.decision = decision;
        this.comment = comment;
        this.decidedAt = Instant.now();
    }
}