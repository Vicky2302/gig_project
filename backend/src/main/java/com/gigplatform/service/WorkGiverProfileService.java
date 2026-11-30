package com.gigplatform.service;

import com.gigplatform.dto.request.WorkGiverProfileRequest;
import com.gigplatform.dto.response.WorkGiverProfileResponse;
import com.gigplatform.entity.User;
import com.gigplatform.entity.WorkGiverProfile;
import com.gigplatform.exception.ResourceNotFoundException;
import com.gigplatform.mapper.ProfileMapper;
import com.gigplatform.repository.WorkGiverProfileRepository;
import com.gigplatform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkGiverProfileService {

    private final WorkGiverProfileRepository workGiverProfileRepository;
    private final ProfileMapper profileMapper;

    @Transactional(readOnly = true)
    public WorkGiverProfileResponse getMyProfile() {
        User user = SecurityUtils.getCurrentUser();
        WorkGiverProfile profile = workGiverProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Work giver profile not found. Create your profile first."));
        return profileMapper.toWorkGiverProfileResponse(profile);
    }

    @Transactional
    public WorkGiverProfileResponse upsertMyProfile(WorkGiverProfileRequest request) {
        User user = SecurityUtils.getCurrentUser();
        WorkGiverProfile profile = workGiverProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> WorkGiverProfile.builder().user(user).build());

        profile.setBusinessName(request.getBusinessName().trim());
        if (request.getBio() != null) {
            profile.setBio(request.getBio().trim());
        }

        WorkGiverProfile saved = workGiverProfileRepository.save(profile);
        return profileMapper.toWorkGiverProfileResponse(saved);
    }
}
