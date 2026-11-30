package com.gigplatform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gigplatform.dto.request.ApplyJobRequest;
import com.gigplatform.dto.request.CreateJobRequest;
import com.gigplatform.dto.request.RatingRequest;
import com.gigplatform.dto.request.RegisterRequest;
import com.gigplatform.dto.request.WorkGiverProfileRequest;
import com.gigplatform.dto.request.WorkerProfileRequest;
import com.gigplatform.entity.AvailabilityStatus;
import com.gigplatform.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the complete Phase 1 business workflow in a single integration test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EndToEndWorkflowTest {

    private static final AtomicInteger PHONE_COUNTER = new AtomicInteger(2000);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullGigMarketplaceWorkflow() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        String giverToken = register(
                "E2E Giver",
                "e2e-giver-" + suffix + "@example.com",
                uniquePhone(),
                Role.ROLE_WORK_GIVER
        );
        String workerToken = register(
                "E2E Worker",
                "e2e-worker-" + suffix + "@example.com",
                uniquePhone(),
                Role.ROLE_WORKER
        );

        Long workerUserId = getUserId(workerToken);

        WorkGiverProfileRequest giverProfile = WorkGiverProfileRequest.builder()
                .businessName("E2E Catering")
                .bio("End-to-end test business")
                .build();
        mockMvc.perform(put("/api/work-givers/me")
                        .header("Authorization", "Bearer " + giverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(giverProfile)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.businessName").value("E2E Catering"));

        CreateJobRequest jobRequest = CreateJobRequest.builder()
                .title("E2E Event Helper")
                .description("Full workflow verification job")
                .category("Restaurant Helper")
                .location("Salem")
                .budget(new BigDecimal("1000.00"))
                .durationHours(6)
                .build();

        MvcResult jobResult = mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + giverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn();

        Long jobId = objectMapper.readTree(jobResult.getResponse().getContentAsString()).get("id").asLong();

        WorkerProfileRequest workerProfile = WorkerProfileRequest.builder()
                .bio("E2E test worker")
                .experienceYears(4)
                .hourlyRate(new BigDecimal("160.00"))
                .availabilityStatus(AvailabilityStatus.AVAILABLE)
                .build();
        mockMvc.perform(put("/api/workers/me")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(workerProfile)))
                .andExpect(status().isOk());

        Long skillId = getFirstSkillId(workerToken);
        mockMvc.perform(post("/api/workers/me/skills")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                com.gigplatform.dto.request.AddSkillRequest.builder().skillId(skillId).build())))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/jobs")
                        .param("location", "Salem")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + jobId + ")]").exists());

        ApplyJobRequest applyRequest = ApplyJobRequest.builder()
                .proposedPrice(new BigDecimal("900.00"))
                .message("Ready for the event")
                .build();

        MvcResult applicationResult = mockMvc.perform(post("/api/jobs/" + jobId + "/applications")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applyRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        Long applicationId = objectMapper.readTree(applicationResult.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(get("/api/jobs/" + jobId + "/applications")
                        .header("Authorization", "Bearer " + giverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].workerName").value("E2E Worker"));

        mockMvc.perform(put("/api/applications/" + applicationId + "/accept")
                        .header("Authorization", "Bearer " + giverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(get("/api/jobs/" + jobId)
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WORKER_SELECTED"))
                .andExpect(jsonPath("$.selectedWorkerId").value(workerUserId.intValue()));

        mockMvc.perform(get("/api/workers/me/jobs")
                        .param("scope", "active")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + jobId + ")].status").value("WORKER_SELECTED"));

        mockMvc.perform(put("/api/jobs/" + jobId + "/start")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(put("/api/jobs/" + jobId + "/complete")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/work-givers/me/jobs")
                        .param("scope", "completed")
                        .header("Authorization", "Bearer " + giverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + jobId + ")].status").value("COMPLETED"));

        RatingRequest ratingRequest = RatingRequest.builder()
                .rating(5)
                .review("Great work on the E2E test")
                .build();

        mockMvc.perform(post("/api/jobs/" + jobId + "/ratings")
                        .header("Authorization", "Bearer " + giverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ratingRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(get("/api/users/" + workerUserId + "/ratings")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageRating").value(5.0))
                .andExpect(jsonPath("$.totalRatings").value(1));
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

    private Long getUserId(String token) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private Long getFirstSkillId(String workerToken) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/workers/skills")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get(0).get("id").asLong();
    }

    private String uniquePhone() {
        int n = PHONE_COUNTER.incrementAndGet() % 100_000_000;
        return "9" + String.format("%09d", n);
    }
}
