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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String workerToken;
    private String worker2Token;
    private String workGiverToken;
    private Long jobId;

    @BeforeAll
    void setUp() throws Exception {
        workerToken = registerAndGetToken("App Worker", "app-worker@example.com", "9876543501", Role.ROLE_WORKER);
        worker2Token = registerAndGetToken("App Worker Two", "app-worker2@example.com", "9876543503", Role.ROLE_WORKER);
        workGiverToken = registerAndGetToken("App Giver", "app-giver@example.com", "9876543502", Role.ROLE_WORK_GIVER);
        jobId = createOpenJob();
    }

    @Test
    void apply_success() throws Exception {
        Long freshJobId = createOpenJob();
        ApplyJobRequest request = ApplyJobRequest.builder()
                .proposedPrice(new BigDecimal("700"))
                .message("I have 5 years of experience")
                .build();

        mockMvc.perform(post("/api/jobs/" + freshJobId + "/applications")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.proposedPrice").value(700));
    }

    @Test
    void apply_duplicate_returnsBadRequest() throws Exception {
        Long freshJobId = createOpenJob();
        ApplyJobRequest request = ApplyJobRequest.builder()
                .proposedPrice(new BigDecimal("650"))
                .message("First application")
                .build();

        mockMvc.perform(post("/api/jobs/" + freshJobId + "/applications")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/jobs/" + freshJobId + "/applications")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Worker has already applied for this job"));
    }

    @Test
    void apply_asWorkGiver_returnsForbidden() throws Exception {
        ApplyJobRequest request = ApplyJobRequest.builder()
                .proposedPrice(new BigDecimal("700"))
                .build();

        mockMvc.perform(post("/api/jobs/" + jobId + "/applications")
                        .header("Authorization", "Bearer " + workGiverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void acceptApplication_selectsWorkerAndRejectsOthers() throws Exception {
        Long freshJobId = createOpenJob();

        Long app1 = applyAndGetId(freshJobId, workerToken, "700", "Worker one");
        applyAndGetId(freshJobId, worker2Token, "650", "Worker two");

        mockMvc.perform(put("/api/applications/" + app1 + "/accept")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(get("/api/jobs/" + freshJobId)
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WORKER_SELECTED"));

        mockMvc.perform(get("/api/jobs/" + freshJobId + "/applications")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.status=='REJECTED')]").exists())
                .andExpect(jsonPath("$[?(@.status=='ACCEPTED')]").exists());
    }

    @Test
    void withdrawApplication_success() throws Exception {
        Long freshJobId = createOpenJob();
        Long applicationId = applyAndGetId(freshJobId, workerToken, "600", "Withdraw me");

        mockMvc.perform(delete("/api/applications/" + applicationId)
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/workers/me/applications")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id==" + applicationId + " && @.status=='WITHDRAWN')]").exists());
    }

    @Test
    void getMyApplications_asWorker_success() throws Exception {
        mockMvc.perform(get("/api/workers/me/applications")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    private Long applyAndGetId(Long targetJobId, String token, String price, String message) throws Exception {
        ApplyJobRequest request = ApplyJobRequest.builder()
                .proposedPrice(new BigDecimal(price))
                .message(message)
                .build();

        MvcResult result = mockMvc.perform(post("/api/jobs/" + targetJobId + "/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private Long createOpenJob() throws Exception {
        CreateJobRequest request = CreateJobRequest.builder()
                .title("Application Test Job")
                .description("Need a helper")
                .category("Restaurant Helper")
                .location("Salem")
                .budget(new BigDecimal("800"))
                .durationHours(6)
                .build();

        MvcResult result = mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + workGiverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private String registerAndGetToken(String name, String email, String phone, Role role) throws Exception {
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
