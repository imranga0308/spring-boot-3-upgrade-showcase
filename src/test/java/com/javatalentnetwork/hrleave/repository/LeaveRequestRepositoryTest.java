package com.javatalentnetwork.hrleave.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.javatalentnetwork.hrleave.domain.LeaveRequest;
import com.javatalentnetwork.hrleave.domain.LeaveRequestStatus;
import com.javatalentnetwork.hrleave.domain.LeaveType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LeaveRequestRepositoryTest {

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Test
    void findOverlapping_detectsIntersectingRanges() {
        LeaveRequest existing = leaveRequestRepository.save(new LeaveRequest(
                99L, LeaveType.ANNUAL, LocalDate.of(2025, 5, 10), LocalDate.of(2025, 5, 12),
                BigDecimal.valueOf(3), "existing"));
        existing.setStatus(LeaveRequestStatus.PENDING_MANAGER);
        leaveRequestRepository.save(existing);

        var overlaps = leaveRequestRepository.findOverlapping(
                99L,
                LocalDate.of(2025, 5, 11),
                LocalDate.of(2025, 5, 13),
                List.of(LeaveRequestStatus.DRAFT, LeaveRequestStatus.REJECTED, LeaveRequestStatus.CANCELLED));

        assertThat(overlaps).hasSize(1);
    }
}