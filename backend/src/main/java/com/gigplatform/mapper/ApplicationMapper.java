package com.gigplatform.mapper;

import com.gigplatform.dto.response.ApplicationResponse;
import com.gigplatform.entity.JobApplication;
import com.gigplatform.entity.WorkerProfile;
import com.gigplatform.repository.RatingRepository;
import com.gigplatform.repository.WorkerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ApplicationMapper {

    private final WorkerProfileRepository workerProfileRepository;
    private final RatingRepository ratingRepository;

    public ApplicationResponse toApplicationResponse(JobApplication application) {
        WorkerProfile profile = workerProfileRepository.findWithSkillsByUserId(application.getWorker().getId())
                .orElse(null);

        List<String> skills = profile == null
                ? Collections.emptyList()
                : profile.getSkills().stream()
                        .map(skill -> skill.getName())
                        .sorted(String.CASE_INSENSITIVE_ORDER)
                        .toList();

        Double averageRating = ratingRepository.findAverageRatingByToUserId(application.getWorker().getId());
        if (averageRating != null) {
            averageRating = Math.round(averageRating * 10.0) / 10.0;
        }

        return ApplicationResponse.builder()
                .id(application.getId())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .jobStatus(application.getJob().getStatus())
                .workerId(application.getWorker().getId())
                .workerName(application.getWorker().getName())
                .experienceYears(profile != null ? profile.getExperienceYears() : null)
                .hourlyRate(profile != null ? profile.getHourlyRate() : null)
                .averageRating(averageRating)
                .skills(skills)
                .status(application.getStatus())
                .proposedPrice(application.getProposedPrice())
                .message(application.getMessage())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}
