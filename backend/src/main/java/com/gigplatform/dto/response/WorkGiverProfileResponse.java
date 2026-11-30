package com.gigplatform.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkGiverProfileResponse {

    private Long id;
    private Long userId;
    private String userName;
    private String businessName;
    private String bio;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
