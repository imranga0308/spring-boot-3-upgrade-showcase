package com.javatalentnetwork.hrleave.repository;

import com.javatalentnetwork.hrleave.domain.LeaveBalance;
import com.javatalentnetwork.hrleave.domain.LeaveType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    Optional<LeaveBalance> findByUserIdAndLeaveTypeAndCalendarYear(Long userId, LeaveType leaveType, int year);

    List<LeaveBalance> findByUserIdAndCalendarYear(Long userId, int year);
}