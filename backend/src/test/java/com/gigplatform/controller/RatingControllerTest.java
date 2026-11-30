package com.gigplatform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gigplatform.dto.request.ApplyJobRequest;
import com.gigplatform.dto.request.CreateJobRequest;
import com.gigplatform.dto.request.RatingRequest;
import com.gigplatform.dto.request.RegisterRequest;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RatingControllerTest {

    private static final AtomicInteger PHONE_COUNTER = new AtomicInteger(1000);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void rateWorker_success() throws Exception {
        TestUsers users = createUsers("success");
        Long jobId = createAndCompleteJob(users);

        RatingRequest request = RatingRequest.builder()
                .rating(5)
                .review("Excellent work")
                .build();

        mockMvc.perform(post("/api/jobs/" + jobId + "/ratings")
                        .header("Authorization", "Bearer " + users.workGiverToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.toUserId").value(users.workerUserId()))
                .andExpect(jsonPath("$.review").value("Excellent work"));

        mockMvc.perform(get("/api/users/" + users.workerUserId() + "/ratings")
                        .header("Authorization", "Bearer " + users.workerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageRating").value(5.0))
                .andExpect(jsonPath("$.totalRatings").value(1));
    }

    @Test
    void rateWorker_beforeCompletion_returnsBadRequest() throws Exception {
        TestUsers users = createUsers("early");
        Long jobId = createOpenJob(users.workGiverToken());

        RatingRequest request = RatingRequest.builder()
                .rating(4)
                .review("Too early")
                .build();

        mockMvc.perform(post("/api/jobs/" + jobId + "/ratings")
                        .header("Authorization", "Bearer " + users.workGiverToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rateWorker_duplicate_returnsBadRequest() throws Exception {
        TestUsers users = createUsers("dup");
        Long jobId = createAndCompleteJob(users);

        RatingRequest request = RatingRequest.builder()
                .rating(4)
                .build();

        mockMvc.perform(post("/api/jobs/" + jobId + "/ratings")
                        .header("Authorization", "Bearer " + users.workGiverToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/jobs/" + jobId + "/ratings")
                        .header("Authorization", "Bearer " + users.workGiverToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rateWorker_asWorker_returnsForbidden() throws Exception {
        TestUsers users = createUsers("forbidden");
        Long jobId = createAndCompleteJob(users);

        RatingRequest request = RatingRequest.builder()
                .rating(3)
                .build();

        mockMvc.perform(post("/api/jobs/" + jobId + "/ratings")
                        .header("Authorization", "Bearer " + users.workerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void rateWorker_invalidRating_returnsBadRequest() throws Exception {
        TestUsers users = createUsers("invalid");
        Long jobId = createAndCompleteJob(users);

        RatingRequest request = RatingRequest.builder()
                .rating(6)
                .build();

        mockMvc.perform(post("/api/jobs/" + jobId + "/ratings")
                        .header("Authorization", "Bearer " + users.workGiverToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    private TestUsers createUsers(String suffix) throws Exception {
        String unique = suffix + "-" + UUID.randomUUID().toString().substring(0, 8);
        String workerToken = register(
                "Rating Worker",
                "rating-worker-" + unique + "@example.com",
                uniquePhone(),
                Role.ROLE_WORKER
        );
        String workGiverToken = register(
                "Rating Giver",
                "rating-giver-" + unique + "@example.com",
                uniquePhone(),
                Role.ROLE_WORK_GIVER
        );
        Long workerUserId = getUserIdFromToken(workerToken);
        return new TestUsers(workerToken, workGiverToken, workerUserId);
    }

    private String uniquePhone() {
        int n = PHONE_COUNTER.incrementAndGet() % 100_000_000;
        return "9" + String.format("%09d", n);
    }

    private Long createAndCompleteJob(TestUsers users) throws Exception {
        Long jobId = createOpenJob(users.workGiverToken());
        Long applicationId = apply(jobId, users.workerToken());

        mockMvc.perform(put("/api/applications/" + applicationId + "/accept")
                        .header("Authorization", "Bearer " + users.workGiverToken()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/jobs/" + jobId + "/start")
                        .header("Authorization", "Bearer " + users.workerToken()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/jobs/" + jobId + "/complete")
                        .header("Authorization", "Bearer " + users.workerToken()))
                .andExpect(status().isOk());

        return jobId;
    }

    private Long createOpenJob(String workGiverToken) throws Exception {
        CreateJobRequest request = CreateJobRequest.builder()
                .title("Rating Job")
                .description("Test rating flow")
                .category("Cook")
                .location("Salem")
                .budget(new BigDecimal("800"))
                .durationHours(4)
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
                .proposedPrice(new BigDecimal("750"))
                .message("Ready")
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

    private Long getUserIdFromToken(String token) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private record TestUsers(String workerToken, String workGiverToken, Long workerUserId) {}
}
