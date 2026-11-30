package com.gigplatform.controller;

import com.gigplatform.dto.request.WorkGiverProfileRequest;
import com.gigplatform.dto.response.JobResponse;
import com.gigplatform.dto.response.WorkGiverProfileResponse;
import com.gigplatform.service.JobService;
import com.gigplatform.service.WorkGiverProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/work-givers")
@PreAuthorize("hasRole('WORK_GIVER')")
@RequiredArgsConstructor
public class WorkGiverController {

    private final WorkGiverProfileService workGiverProfileService;
    private final JobService jobService;

    @GetMapping("/me")
    public ResponseEntity<WorkGiverProfileResponse> getMyProfile() {
        return ResponseEntity.ok(workGiverProfileService.getMyProfile());
    }

    @PutMapping("/me")
    public ResponseEntity<WorkGiverProfileResponse> updateMyProfile(@Valid @RequestBody WorkGiverProfileRequest request) {
        return ResponseEntity.ok(workGiverProfileService.upsertMyProfile(request));
    }

    @GetMapping("/me/jobs")
    public ResponseEntity<List<JobResponse>> getMyJobs(
            @RequestParam(required = false) String scope
    ) {
        return ResponseEntity.ok(jobService.getMyJobs(scope));
    }
}
