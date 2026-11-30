package com.gigplatform.service;

import com.gigplatform.dto.request.AddSkillRequest;
import com.gigplatform.dto.request.WorkerProfileRequest;
import com.gigplatform.dto.response.SkillResponse;
import com.gigplatform.dto.response.WorkerProfileResponse;
import com.gigplatform.entity.AvailabilityStatus;
import com.gigplatform.entity.Skill;
import com.gigplatform.entity.User;
import com.gigplatform.entity.WorkerProfile;
import com.gigplatform.exception.BusinessRuleException;
import com.gigplatform.exception.ResourceNotFoundException;
import com.gigplatform.mapper.ProfileMapper;
import com.gigplatform.repository.SkillRepository;
import com.gigplatform.repository.WorkerProfileRepository;
import com.gigplatform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkerProfileService {

    private final WorkerProfileRepository workerProfileRepository;
    private final SkillRepository skillRepository;
    private final ProfileMapper profileMapper;
    private final RatingService ratingService;

    @Transactional(readOnly = true)
    public WorkerProfileResponse getMyProfile() {
        User user = SecurityUtils.getCurrentUser();
        WorkerProfile profile = workerProfileRepository.findWithSkillsByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker profile not found. Create your profile first."));
        return enrichWithAverageRating(profileMapper.toWorkerProfileResponse(profile));
    }

    private WorkerProfileResponse enrichWithAverageRating(WorkerProfileResponse response) {
        response.setAverageRating(ratingService.getAverageRatingForUser(response.getUserId()));
        return response;
    }

    @Transactional
    public WorkerProfileResponse upsertMyProfile(WorkerProfileRequest request) {
        User user = SecurityUtils.getCurrentUser();
        WorkerProfile profile = workerProfileRepository.findWithSkillsByUserId(user.getId())
                .orElseGet(() -> WorkerProfile.builder()
                        .user(user)
                        .availabilityStatus(AvailabilityStatus.AVAILABLE)
                        .build());

        if (request.getBio() != null) {
            profile.setBio(request.getBio().trim());
        }
        if (request.getExperienceYears() != null) {
            profile.setExperienceYears(request.getExperienceYears());
        }
        if (request.getHourlyRate() != null) {
            profile.setHourlyRate(request.getHourlyRate());
        }
        if (request.getAvailabilityStatus() != null) {
            profile.setAvailabilityStatus(request.getAvailabilityStatus());
        }

        WorkerProfile saved = workerProfileRepository.save(profile);
        return enrichWithAverageRating(profileMapper.toWorkerProfileResponse(saved));
    }

    @Transactional
    public WorkerProfileResponse addSkill(AddSkillRequest request) {
        User user = SecurityUtils.getCurrentUser();
        WorkerProfile profile = workerProfileRepository.findWithSkillsByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker profile not found. Create your profile first."));

        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        if (profile.getSkills().stream().anyMatch(s -> s.getId().equals(skill.getId()))) {
            throw new BusinessRuleException("Skill already added to profile");
        }

        profile.getSkills().add(skill);
        WorkerProfile saved = workerProfileRepository.save(profile);
        return enrichWithAverageRating(profileMapper.toWorkerProfileResponse(saved));
    }

    @Transactional
    public WorkerProfileResponse removeSkill(Long skillId) {
        User user = SecurityUtils.getCurrentUser();
        WorkerProfile profile = workerProfileRepository.findWithSkillsByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker profile not found"));

        boolean removed = profile.getSkills().removeIf(skill -> skill.getId().equals(skillId));
        if (!removed) {
            throw new ResourceNotFoundException("Skill not found on profile");
        }

        WorkerProfile saved = workerProfileRepository.save(profile);
        return enrichWithAverageRating(profileMapper.toWorkerProfileResponse(saved));
    }

    @Transactional(readOnly = true)
    public List<SkillResponse> getAllSkills() {
        return skillRepository.findAll().stream()
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .map(profileMapper::toSkillResponse)
                .toList();
    }
}
