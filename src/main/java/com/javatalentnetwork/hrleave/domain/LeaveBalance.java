package com.javatalentnetwork.hrleave.domain;

import java.math.BigDecimal;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Entity
@Table(name = "leave_balance", uniqueConstraints = {
        @UniqueConstraint(name = "uk_leave_balance_user_type_year",
                columnNames = {"user_id", "leave_type", "calendar_year"})
})
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "leave_balance_seq")
    @SequenceGenerator(name = "leave_balance_seq", sequenceName = "leave_balance_seq", allocationSize = 1)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false, length = 32)
    private LeaveType leaveType;

    @Column(name = "calendar_year", nullable = false)
    private int calendarYear;

    @Column(name = "days_remaining", nullable = false, precision = 6, scale = 1)
    private BigDecimal daysRemaining;

    protected LeaveBalance() {
    }

    public LeaveBalance(Long userId, LeaveType leaveType, int calendarYear, BigDecimal daysRemaining) {
        this.userId = userId;
        this.leaveType = leaveType;
        this.calendarYear = calendarYear;
        this.daysRemaining = daysRemaining;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public int getCalendarYear() {
        return calendarYear;
    }

    public BigDecimal getDaysRemaining() {
        return daysRemaining;
    }

    public void deduct(BigDecimal days) {
        this.daysRemaining = daysRemaining.subtract(days);
    }

    public void replaceEntitlement(BigDecimal days) {
        this.daysRemaining = days;
    }
}