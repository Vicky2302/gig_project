package com.gigplatform.controller;

import com.gigplatform.dto.request.ApplyJobRequest;
import com.gigplatform.dto.response.ApplicationResponse;
import com.gigplatform.dto.response.JobResponse;
import com.gigplatform.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/api/jobs/{jobId}/applications")
    @PreAuthorize("hasRole('WORKER')")
    public ResponseEntity<ApplicationResponse> apply(
            @PathVariable Long jobId,
            @Valid @RequestBody ApplyJobRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.apply(jobId, request));
    }

    @GetMapping("/api/jobs/{jobId}/applications")
    @PreAuthorize("hasRole('WORK_GIVER')")
    public ResponseEntity<List<ApplicationResponse>> getJobApplications(@PathVariable Long jobId) {
        return ResponseEntity.ok(applicationService.getJobApplications(jobId));
    }

    @PutMapping("/api/applications/{id}/accept")
    @PreAuthorize("hasRole('WORK_GIVER')")
    public ResponseEntity<ApplicationResponse> acceptApplication(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.acceptApplication(id));
    }

    @PutMapping("/api/applications/{id}/reject")
    @PreAuthorize("hasRole('WORK_GIVER')")
    public ResponseEntity<ApplicationResponse> rejectApplication(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.rejectApplication(id));
    }

    @DeleteMapping("/api/applications/{id}")
    @PreAuthorize("hasRole('WORKER')")
    public ResponseEntity<Void> withdrawApplication(@PathVariable Long id) {
        applicationService.withdraw(id);
        return ResponseEntity.noContent().build();
    }
}
