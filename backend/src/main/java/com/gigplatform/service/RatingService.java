package com.gigplatform.service;

import com.gigplatform.dto.request.RatingRequest;
import com.gigplatform.dto.response.RatingResponse;
import com.gigplatform.dto.response.UserRatingsResponse;
import com.gigplatform.entity.Job;
import com.gigplatform.entity.JobStatus;
import com.gigplatform.entity.Rating;
import com.gigplatform.entity.Role;
import com.gigplatform.entity.User;
import com.gigplatform.exception.DuplicateRatingException;
import com.gigplatform.exception.ForbiddenException;
import com.gigplatform.exception.InvalidJobStateException;
import com.gigplatform.exception.ResourceNotFoundException;
import com.gigplatform.mapper.RatingMapper;
import com.gigplatform.repository.JobRepository;
import com.gigplatform.repository.RatingRepository;
import com.gigplatform.repository.UserRepository;
import com.gigplatform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final RatingMapper ratingMapper;

    @Transactional
    public RatingResponse rateWorker(Long jobId, RatingRequest request) {
        User workGiver = SecurityUtils.getCurrentUser();
        ensureWorkGiver(workGiver);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getWorkGiver().getId().equals(workGiver.getId())) {
            throw new ForbiddenException("You can only rate workers on your own jobs");
        }

        if (job.getStatus() != JobStatus.COMPLETED) {
            throw new InvalidJobStateException("Job must be completed before rating the worker");
        }

        if (job.getSelectedWorker() == null) {
            throw new InvalidJobStateException("Job has no selected worker to rate");
        }

        if (ratingRepository.existsByJobIdAndFromUserId(jobId, workGiver.getId())) {
            throw new DuplicateRatingException("You have already rated this job");
        }

        Rating rating = Rating.builder()
                .job(job)
                .fromUser(workGiver)
                .toUser(job.getSelectedWorker())
                .rating(request.getRating())
                .review(request.getReview() != null ? request.getReview().trim() : null)
                .build();

        return ratingMapper.toRatingResponse(ratingRepository.save(rating));
    }

    @Transactional(readOnly = true)
    public UserRatingsResponse getRatingsForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<RatingResponse> ratings = ratingRepository.findByToUserIdWithDetails(userId).stream()
                .map(ratingMapper::toRatingResponse)
                .toList();

        Double average = ratingRepository.findAverageRatingByToUserId(userId);

        return UserRatingsResponse.builder()
                .userId(user.getId())
                .userName(user.getName())
                .averageRating(average != null ? roundAverage(average) : null)
                .totalRatings(ratings.size())
                .ratings(ratings)
                .build();
    }

    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsForJob(Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found");
        }

        return ratingRepository.findByJobIdWithDetails(jobId).stream()
                .map(ratingMapper::toRatingResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Double getAverageRatingForUser(Long userId) {
        Double average = ratingRepository.findAverageRatingByToUserId(userId);
        return average != null ? roundAverage(average) : null;
    }

    private void ensureWorkGiver(User user) {
        if (user.getRole() != Role.ROLE_WORK_GIVER) {
            throw new ForbiddenException("Only work givers can rate workers");
        }
    }

    private double roundAverage(double average) {
        return Math.round(average * 10.0) / 10.0;
    }
}
