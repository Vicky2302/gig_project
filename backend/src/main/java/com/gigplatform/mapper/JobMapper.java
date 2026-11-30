package com.gigplatform.mapper;

import com.gigplatform.dto.response.JobResponse;
import com.gigplatform.entity.Job;
import com.gigplatform.entity.WorkGiverProfile;
import com.gigplatform.repository.WorkGiverProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobMapper {

    private final WorkGiverProfileRepository workGiverProfileRepository;

    public JobResponse toJobResponse(Job job) {
        String businessName = workGiverProfileRepository.findByUserId(job.getWorkGiver().getId())
                .map(WorkGiverProfile::getBusinessName)
                .orElse(null);

        return JobResponse.builder()
                .id(job.getId())
                .workGiverId(job.getWorkGiver().getId())
                .workGiverName(job.getWorkGiver().getName())
                .businessName(businessName)
                .title(job.getTitle())
                .description(job.getDescription())
                .category(job.getCategory())
                .location(job.getLocation())
                .budget(job.getBudget())
                .durationHours(job.getDurationHours())
                .status(job.getStatus())
                .selectedWorkerId(job.getSelectedWorker() != null ? job.getSelectedWorker().getId() : null)
                .selectedWorkerName(job.getSelectedWorker() != null ? job.getSelectedWorker().getName() : null)
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }
}
