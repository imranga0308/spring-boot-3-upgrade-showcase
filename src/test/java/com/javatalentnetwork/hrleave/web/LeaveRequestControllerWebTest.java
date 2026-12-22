package com.javatalentnetwork.hrleave.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.javatalentnetwork.hrleave.config.SecurityConfig;
import com.javatalentnetwork.hrleave.domain.LeaveRequest;
import com.javatalentnetwork.hrleave.domain.LeaveType;
import com.javatalentnetwork.hrleave.security.JwtAuthenticationFilter;
import com.javatalentnetwork.hrleave.service.LeaveWorkflowService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(
        controllers = LeaveRequestController.class,
        excludeAutoConfiguration = SecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = SecurityConfig.class)
)
@AutoConfigureMockMvc(addFilters = false)
class LeaveRequestControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LeaveWorkflowService leaveWorkflowService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @WithMockUser(username = "alice", roles = "EMPLOYEE")
    void listWithoutTrailingSlashIsOk() throws Exception {
        when(leaveWorkflowService.list(any(), any(), any()))
                .thenReturn(new PageImpl<>(java.util.List.of(new LeaveRequest(
                        1L, LeaveType.ANNUAL, LocalDate.of(2025, 1, 2), LocalDate.of(2025, 1, 3),
                        BigDecimal.ONE, "test"))));

        mockMvc.perform(get("/api/leave-requests"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "alice", roles = "EMPLOYEE")
    void listWithTrailingSlashIsNotFoundInBoot3() throws Exception {
        when(leaveWorkflowService.list(any(), any(), any()))
                .thenReturn(new PageImpl<>(java.util.List.of()));

        mockMvc.perform(get("/api/leave-requests/"))
                .andExpect(status().isNotFound());
    }
}