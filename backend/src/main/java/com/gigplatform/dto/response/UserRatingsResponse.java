package com.gigplatform.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRatingsResponse {

    private Long userId;
    private String userName;
    private Double averageRating;
    private int totalRatings;
    private List<RatingResponse> ratings;
}
