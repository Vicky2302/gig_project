package com.gigplatform.controller;

import com.gigplatform.dto.request.AddSkillRequest;
import com.gigplatform.dto.request.WorkerProfileRequest;
import com.gigplatform.dto.response.ApplicationResponse;
import com.gigplatform.dto.response.JobResponse;
import com.gigplatform.dto.response.SkillResponse;
import com.gigplatform.dto.response.WorkerProfileResponse;
import com.gigplatform.service.ApplicationService;
import com.gigplatform.service.JobService;
import com.gigplatform.service.WorkerProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workers")
@PreAuthorize("hasRole('WORKER')")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerProfileService workerProfileService;
    private final ApplicationService applicationService;
    private final JobService jobService;

    @GetMapping("/me")
    public ResponseEntity<WorkerProfileResponse> getMyProfile() {
        return ResponseEntity.ok(workerProfileService.getMyProfile());
    }

    @PutMapping("/me")
    public ResponseEntity<WorkerProfileResponse> updateMyProfile(@Valid @RequestBody WorkerProfileRequest request) {
        return ResponseEntity.ok(workerProfileService.upsertMyProfile(request));
    }

    @PostMapping("/me/skills")
    public ResponseEntity<WorkerProfileResponse> addSkill(@Valid @RequestBody AddSkillRequest request) {
        return ResponseEntity.ok(workerProfileService.addSkill(request));
    }

    @DeleteMapping("/me/skills/{skillId}")
    public ResponseEntity<WorkerProfileResponse> removeSkill(@PathVariable Long skillId) {
        return ResponseEntity.ok(workerProfileService.removeSkill(skillId));
    }

    @GetMapping("/skills")
    public ResponseEntity<List<SkillResponse>> getSkills() {
        return ResponseEntity.ok(workerProfileService.getAllSkills());
    }

    @GetMapping("/me/applications")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications() {
        return ResponseEntity.ok(applicationService.getMyApplications());
    }

    @GetMapping("/me/jobs")
    public ResponseEntity<List<JobResponse>> getMyJobs(
            @RequestParam(required = false) String scope
    ) {
        return ResponseEntity.ok(jobService.getAssignedJobsForWorker(scope));
    }
}
