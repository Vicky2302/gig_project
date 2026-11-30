package com.gigplatform.mapper;

import com.gigplatform.dto.response.SkillResponse;
import com.gigplatform.dto.response.WorkGiverProfileResponse;
import com.gigplatform.dto.response.WorkerProfileResponse;
import com.gigplatform.entity.Skill;
import com.gigplatform.entity.WorkGiverProfile;
import com.gigplatform.entity.WorkerProfile;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Component
public class ProfileMapper {

    public WorkerProfileResponse toWorkerProfileResponse(WorkerProfile profile) {
        return WorkerProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .userName(profile.getUser().getName())
                .bio(profile.getBio())
                .experienceYears(profile.getExperienceYears())
                .hourlyRate(profile.getHourlyRate())
                .availabilityStatus(profile.getAvailabilityStatus())
                .skills(toSkillResponses(profile.getSkills()))
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    public WorkGiverProfileResponse toWorkGiverProfileResponse(WorkGiverProfile profile) {
        return WorkGiverProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .userName(profile.getUser().getName())
                .businessName(profile.getBusinessName())
                .bio(profile.getBio())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    public SkillResponse toSkillResponse(Skill skill) {
        return SkillResponse.builder()
                .id(skill.getId())
                .name(skill.getName())
                .build();
    }

    public List<SkillResponse> toSkillResponses(Set<Skill> skills) {
        return skills.stream()
                .sorted(Comparator.comparing(Skill::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toSkillResponse)
                .toList();
    }
}
