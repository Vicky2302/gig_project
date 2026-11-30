package com.gigplatform.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gigplatform.dto.request.AddSkillRequest;
import com.gigplatform.dto.request.RegisterRequest;
import com.gigplatform.dto.request.WorkGiverProfileRequest;
import com.gigplatform.dto.request.WorkerProfileRequest;
import com.gigplatform.entity.AvailabilityStatus;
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
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String workerToken;
    private String workGiverToken;

    @BeforeAll
    void setUp() throws Exception {
        workerToken = registerAndGetToken("Worker Profile", "worker-profile@example.com", "9876543301", Role.ROLE_WORKER);
        workGiverToken = registerAndGetToken("Hotel Owner", "workgiver-profile@example.com", "9876543302", Role.ROLE_WORK_GIVER);
    }

    @Test
    void workerGetProfile_beforeCreate_returnsNotFound() throws Exception {
        String freshWorkerToken = registerAndGetToken(
                "Fresh Worker",
                "fresh-worker@example.com",
                "9876543399",
                Role.ROLE_WORKER
        );

        mockMvc.perform(get("/api/workers/me")
                        .header("Authorization", "Bearer " + freshWorkerToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void workerCreateAndGetProfile_success() throws Exception {
        WorkerProfileRequest request = WorkerProfileRequest.builder()
                .bio("Experienced helper")
                .experienceYears(5)
                .hourlyRate(new BigDecimal("150.00"))
                .availabilityStatus(AvailabilityStatus.AVAILABLE)
                .build();

        mockMvc.perform(put("/api/workers/me")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Experienced helper"))
                .andExpect(jsonPath("$.experienceYears").value(5))
                .andExpect(jsonPath("$.hourlyRate").value(150.00))
                .andExpect(jsonPath("$.availabilityStatus").value("AVAILABLE"));

        mockMvc.perform(get("/api/workers/me")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("Worker Profile"));
    }

    @Test
    void workerAddAndRemoveSkill_success() throws Exception {
        mockMvc.perform(put("/api/workers/me")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(WorkerProfileRequest.builder()
                                .bio("Skilled worker")
                                .experienceYears(3)
                                .hourlyRate(new BigDecimal("120.00"))
                                .build())))
                .andExpect(status().isOk());

        MvcResult skillsResult = mockMvc.perform(get("/api/workers/skills")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode skills = objectMapper.readTree(skillsResult.getResponse().getContentAsString());
        Long skillId = skills.get(0).get("id").asLong();

        AddSkillRequest addSkill = AddSkillRequest.builder().skillId(skillId).build();

        mockMvc.perform(post("/api/workers/me/skills")
                        .header("Authorization", "Bearer " + workerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addSkill)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skills[0].id").value(skillId));

        mockMvc.perform(delete("/api/workers/me/skills/" + skillId)
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skills").isEmpty());
    }

    @Test
    void workGiverCreateAndGetProfile_success() throws Exception {
        WorkGiverProfileRequest request = WorkGiverProfileRequest.builder()
                .businessName("Annapoorna Restaurant")
                .bio("Family restaurant in Salem")
                .build();

        mockMvc.perform(put("/api/work-givers/me")
                        .header("Authorization", "Bearer " + workGiverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.businessName").value("Annapoorna Restaurant"));

        mockMvc.perform(get("/api/work-givers/me")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("Hotel Owner"));
    }

    @Test
    void workerCannotAccessWorkGiverProfile_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/work-givers/me")
                        .header("Authorization", "Bearer " + workerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void workGiverCannotAccessWorkerProfile_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/workers/me")
                        .header("Authorization", "Bearer " + workGiverToken))
                .andExpect(status().isForbidden());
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
