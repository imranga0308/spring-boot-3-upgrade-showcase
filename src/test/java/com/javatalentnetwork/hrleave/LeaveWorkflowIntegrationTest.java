package com.javatalentnetwork.hrleave;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LeaveWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void annualLeave_shortTrip_managerApprovesWithoutHr() throws Exception {
        String employeeToken = login("alice");
        String managerToken = login("bob");

        long requestId = createAndSubmitRequest(employeeToken, "ANNUAL", "2025-06-02", "2025-06-04");

        mockMvc.perform(post("/api/leave-requests/" + requestId + "/manager-decision")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approved\": true, \"comment\": \"enjoy\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(get("/api/leave-balances/users/1?year=2025")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].daysRemaining").value(9.0));
    }

    @Test
    void sickLeave_routesThroughHr() throws Exception {
        String employeeToken = login("alice");
        String managerToken = login("bob");
        String hrToken = login("carol");

        long requestId = createAndSubmitRequest(employeeToken, "SICK", "2025-07-01", "2025-07-02");

        mockMvc.perform(post("/api/leave-requests/" + requestId + "/manager-decision")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approved\": true, \"comment\": \"rest up\"}"))
                .andExpect(jsonPath("$.status").value("PENDING_HR"));

        mockMvc.perform(post("/api/leave-requests/" + requestId + "/hr-decision")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approved\": true, \"comment\": \"recorded\"}"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    private long createAndSubmitRequest(String token, String leaveType, String start, String end) throws Exception {
        MvcResult create = mockMvc.perform(post("/api/leave-requests")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(
                                "{\"leaveType\":\"%s\",\"startDate\":\"%s\",\"endDate\":\"%s\",\"reason\":\"pto\"}",
                                leaveType, start, end)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode created = objectMapper.readTree(create.getResponse().getContentAsString());
        long id = created.get("id").asLong();

        mockMvc.perform(post("/api/leave-requests/" + id + "/submit")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        return id;
    }

    private String login(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.get("accessToken").asText()).isNotBlank();
        return json.get("accessToken").asText();
    }
}