package com.gigplatform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gigplatform.dto.request.ApplyJobRequest;
import com.gigplatform.dto.request.CreateJobRequest;
import com.gigplatform.dto.request.RegisterRequest;
import com.gigplatform.entity.Role;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class JobLifecycleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String workerToken;
    private String otherWorkerToken;
    private String workGiverToken;

    @BeforeAll
    void setUp() throws Exception {
        workerToken = register("Lifecycle Worker", "lifecycle-worker@example.com", "9876543601", Role.ROLE_WORKER);
        otherWorkerToken = register("Other Worker", "other-worker@example.com", "9876543603", Role.ROLE_WORKER);
        workGiverToken = register("Lifecycle Giver", "lifecycle-giver@example.com", "9876543602", Role.ROLE_WORK_GIVER);
    }

    @Test
    void startAndCompleteJob_success() throws Exception {
        Long jobId = createJob();
        Long applicationId = apply(jobId, workerToken);

        mockMvc.perform(put("/api/applications/" + applicationId + "/accept")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/jobs/" + jobId + "/start")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(put("/api/jobs/" + jobId + "/complete")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void startJob_asNonSelectedWorker_returnsForbidden() throws Exception {
        Long jobId = createJob();
        Long applicationId = apply(jobId, workerToken);

        mockMvc.perform(put("/api/applications/" + applicationId + "/accept")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/jobs/" + jobId + "/start")
                        .header("Authorization", "Bearer " + otherWorkerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void startJob_invalidState_returnsBadRequest() throws Exception {
        Long jobId = createJob();

        mockMvc.perform(put("/api/jobs/" + jobId + "/start")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void completeJob_beforeStart_returnsBadRequest() throws Exception {
        Long jobId = createJob();
        Long applicationId = apply(jobId, workerToken);

        mockMvc.perform(put("/api/applications/" + applicationId + "/accept")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/jobs/" + jobId + "/complete")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void startJob_asWorkGiver_returnsForbidden() throws Exception {
        Long jobId = createJob();

        mockMvc.perform(put("/api/jobs/" + jobId + "/start")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isForbidden());
    }

    private Long createJob() throws Exception {
        CreateJobRequest request = CreateJobRequest.builder()
                .title("Lifecycle Job")
                .description("Test lifecycle")
                .category("Cook")
                .location("Salem")
                .budget(new BigDecimal("900"))
                .durationHours(5)
                .build();

        MvcResult result = mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + workGiverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private Long apply(Long jobId, String token) throws Exception {
        ApplyJobRequest request = ApplyJobRequest.builder()
                .proposedPrice(new BigDecimal("800"))
                .message("Ready to work")
                .build();

        MvcResult result = mockMvc.perform(post("/api/jobs/" + jobId + "/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private String register(String name, String email, String phone, Role role) throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .name(name)
                .email(email)
                .phone(phone)
                .password("Password1")
                .role(role)
                .build();

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
