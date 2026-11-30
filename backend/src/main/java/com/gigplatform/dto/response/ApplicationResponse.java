package com.gigplatform.dto.response;

import com.gigplatform.entity.ApplicationStatus;
import com.gigplatform.entity.JobStatus;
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
public class ApplicationResponse {

    private Long id;
    private Long jobId;
    private String jobTitle;
    private JobStatus jobStatus;
    private Long workerId;
    private String workerName;
    private Integer experienceYears;
    private BigDecimal hourlyRate;
    private Double averageRating;
    private List<String> skills;
    private ApplicationStatus status;
    private BigDecimal proposedPrice;
    private String message;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
