package com.gigplatform.dto.response;

import com.gigplatform.entity.AvailabilityStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkerProfileResponse {

    private Long id;
    private Long userId;
    private String userName;
    private String bio;
    private Integer experienceYears;
    private BigDecimal hourlyRate;
    private AvailabilityStatus availabilityStatus;
    private List<SkillResponse> skills;
    private Double averageRating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
