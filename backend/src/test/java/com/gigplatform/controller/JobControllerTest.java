package com.gigplatform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gigplatform.dto.request.CreateJobRequest;
import com.gigplatform.dto.request.RegisterRequest;
import com.gigplatform.dto.request.UpdateJobRequest;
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

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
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
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String workerToken;
    private String workGiverToken;

    @BeforeAll
    void setUp() throws Exception {
        workerToken = registerAndGetToken("Job Worker", "job-worker@example.com", "9876543401", Role.ROLE_WORKER);
        workGiverToken = registerAndGetToken("Job Giver", "job-giver@example.com", "9876543402", Role.ROLE_WORK_GIVER);
    }

    @Test
    void createJob_asWorkGiver_success() throws Exception {
        CreateJobRequest request = CreateJobRequest.builder()
                .title("Restaurant Helper")
                .description("Need help for evening shift")
                .category("Restaurant Helper")
                .location("Salem")
                .budget(new BigDecimal("800"))
                .durationHours(6)
                .build();

        mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + workGiverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Restaurant Helper"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.location").value("Salem"));
    }

    @Test
    void createJob_asWorker_returnsForbidden() throws Exception {
        CreateJobRequest request = CreateJobRequest.builder()
                .title("Electrician Job")
                .description("Fix wiring")
                .category("Electrician")
                .location("Chennai")
                .budget(new BigDecimal("500"))
                .durationHours(3)
                .build();

        mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void listJobs_filtersOpenJobs() throws Exception {
        createSampleJob("Filter Job", "Salem", "Cook");

        mockMvc.perform(get("/api/jobs")
                        .header("Authorization", "Bearer " + workerToken)
                        .param("location", "Salem")
                        .param("category", "Cook"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].status").value("OPEN"));
    }

    @Test
    void updateJob_asOwner_success() throws Exception {
        Long jobId = createSampleJob("Editable Job", "Coimbatore", "Plumber");

        UpdateJobRequest update = UpdateJobRequest.builder()
                .title("Updated Plumber Job")
                .budget(new BigDecimal("900"))
                .build();

        mockMvc.perform(put("/api/jobs/" + jobId)
                        .header("Authorization", "Bearer " + workGiverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Plumber Job"))
                .andExpect(jsonPath("$.budget").value(900));
    }

    @Test
    void cancelJob_asOwner_success() throws Exception {
        Long jobId = createSampleJob("Cancel Me", "Madurai", "Delivery Helper");

        mockMvc.perform(put("/api/jobs/" + jobId + "/cancel")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void getMyJobs_asWorkGiver_success() throws Exception {
        createSampleJob("My Job", "Salem", "Restaurant Helper");

        mockMvc.perform(get("/api/work-givers/me/jobs")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void updateJob_asWorker_returnsForbidden() throws Exception {
        Long jobId = createSampleJob("Protected Job", "Erode", "Cook");

        UpdateJobRequest update = UpdateJobRequest.builder().title("Hacked").build();

        mockMvc.perform(put("/api/jobs/" + jobId)
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isForbidden());
    }

    private Long createSampleJob(String title, String location, String category) throws Exception {
        CreateJobRequest request = CreateJobRequest.builder()
                .title(title)
                .description("Sample job description")
                .category(category)
                .location(location)
                .budget(new BigDecimal("700"))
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
