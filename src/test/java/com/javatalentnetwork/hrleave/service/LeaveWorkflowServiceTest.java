package com.javatalentnetwork.hrleave.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javatalentnetwork.hrleave.domain.LeaveRequest;
import com.javatalentnetwork.hrleave.domain.LeaveRequestStatus;
import com.javatalentnetwork.hrleave.domain.LeaveType;
import com.javatalentnetwork.hrleave.domain.Role;
import com.javatalentnetwork.hrleave.domain.UserAccount;
import com.javatalentnetwork.hrleave.repository.LeaveRequestRepository;
import com.javatalentnetwork.hrleave.repository.UserAccountRepository;
import com.javatalentnetwork.hrleave.web.error.ConflictException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LeaveWorkflowServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private LeaveBalanceService leaveBalanceService;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private LeaveWorkflowService service;

    private LeaveRequest draft;

    @BeforeEach
    void setUp() {
        draft = new LeaveRequest(1L, LeaveType.ANNUAL, LocalDate.of(2025, 3, 3), LocalDate.of(2025, 3, 5),
                new BigDecimal("3.0"), "family trip");
    }

    @Test
    void submit_movesRequestToPendingManager() {
        when(leaveRequestRepository.findWithEmployeeById(10L)).thenReturn(Optional.of(draft));
        when(leaveRequestRepository.findOverlapping(eq(1L), any(), any(), any())).thenReturn(Collections.emptyList());
        when(userAccountRepository.findById(1L)).thenReturn(Optional.of(
                new UserAccount("alice", "hash", "Alice", Role.EMPLOYEE, 2L)));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequest submitted = service.submit(10L, 1L);

        assertThat(submitted.getStatus()).isEqualTo(LeaveRequestStatus.PENDING_MANAGER);
        assertThat(submitted.getApprovalSteps()).hasSize(1);
        verify(leaveBalanceService).assertSufficientBalance(1L, LeaveType.ANNUAL, 2025, new BigDecimal("3.0"));
    }

    @Test
    void submit_rejectsOverlappingRequests() {
        when(leaveRequestRepository.findWithEmployeeById(10L)).thenReturn(Optional.of(draft));
        when(leaveRequestRepository.findOverlapping(eq(1L), any(), any(), any()))
                .thenReturn(Collections.singletonList(
                        new LeaveRequest(1L, LeaveType.ANNUAL, LocalDate.of(2025, 3, 4), LocalDate.of(2025, 3, 5),
                                BigDecimal.ONE, "other")));

        assertThatThrownBy(() -> service.submit(10L, 1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("overlap");
    }
}