package com.javatalentnetwork.hrleave.repository;

import com.javatalentnetwork.hrleave.domain.LeaveRequest;
import com.javatalentnetwork.hrleave.domain.LeaveRequestStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    Page<LeaveRequest> findByEmployeeId(Long employeeId, Pageable pageable);

    Page<LeaveRequest> findByStatus(LeaveRequestStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "employee")
    Optional<LeaveRequest> findWithEmployeeById(Long id);

    @Query("select lr from LeaveRequest lr where lr.employeeId = :employeeId "
            + "and lr.status not in :ignored "
            + "and lr.startDate <= :endDate and lr.endDate >= :startDate")
    List<LeaveRequest> findOverlapping(@Param("employeeId") Long employeeId,
                                       @Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate,
                                       @Param("ignored") Collection<LeaveRequestStatus> ignored);

    @EntityGraph(attributePaths = "employee")
    @Query("select lr from LeaveRequest lr order by lr.createdAt desc")
    Page<LeaveRequest> findAllForListing(Pageable pageable);
}