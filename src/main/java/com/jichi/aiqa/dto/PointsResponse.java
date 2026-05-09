package com.jichi.aiqa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsResponse {
    private String userId;
    private int points;
    private int level;
    private LocalDateTime lastUpdated;
}
