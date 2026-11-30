package com.gigplatform.dto.response;

import com.gigplatform.entity.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {

    private Long id;
    private Long workGiverId;
    private String workGiverName;
    private String businessName;
    private String title;
    private String description;
    private String category;
    private String location;
    private BigDecimal budget;
    private Integer durationHours;
    private JobStatus status;
    private Long selectedWorkerId;
    private String selectedWorkerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
