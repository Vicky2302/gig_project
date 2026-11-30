package com.gigplatform.controller;

import com.gigplatform.dto.request.RatingRequest;
import com.gigplatform.dto.response.RatingResponse;
import com.gigplatform.dto.response.UserRatingsResponse;
import com.gigplatform.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping("/jobs/{jobId}/ratings")
    @PreAuthorize("hasRole('WORK_GIVER')")
    public ResponseEntity<RatingResponse> rateWorker(
            @PathVariable Long jobId,
            @Valid @RequestBody RatingRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ratingService.rateWorker(jobId, request));
    }

    @GetMapping("/users/{userId}/ratings")
    public ResponseEntity<UserRatingsResponse> getUserRatings(@PathVariable Long userId) {
        return ResponseEntity.ok(ratingService.getRatingsForUser(userId));
    }

    @GetMapping("/jobs/{jobId}/ratings")
    public ResponseEntity<List<RatingResponse>> getJobRatings(@PathVariable Long jobId) {
        return ResponseEntity.ok(ratingService.getRatingsForJob(jobId));
    }
}
