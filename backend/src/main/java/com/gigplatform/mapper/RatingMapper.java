package com.gigplatform.mapper;

import com.gigplatform.dto.response.RatingResponse;
import com.gigplatform.entity.Rating;
import org.springframework.stereotype.Component;

@Component
public class RatingMapper {

    public RatingResponse toRatingResponse(Rating rating) {
        return RatingResponse.builder()
                .id(rating.getId())
                .jobId(rating.getJob().getId())
                .jobTitle(rating.getJob().getTitle())
                .fromUserId(rating.getFromUser().getId())
                .fromUserName(rating.getFromUser().getName())
                .toUserId(rating.getToUser().getId())
                .toUserName(rating.getToUser().getName())
                .rating(rating.getRating())
                .review(rating.getReview())
                .createdAt(rating.getCreatedAt())
                .build();
    }
}
