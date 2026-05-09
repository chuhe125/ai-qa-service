package com.jichi.aiqa.controller;

import com.jichi.aiqa.dto.LeaderboardEntry;
import com.jichi.aiqa.dto.PointsRequest;
import com.jichi.aiqa.dto.PointsResponse;
import com.jichi.aiqa.entity.UserPoints;
import com.jichi.aiqa.service.UserPointsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class UserPointsController {

    private final UserPointsService pointsService;

    @PostMapping("/add")
    public ResponseEntity<PointsResponse> addPoints(@RequestBody PointsRequest request) {
        return ResponseEntity.ok(toResponse(pointsService.addPoints(request.getUserId(), request.getPoints())));
    }

    @PostMapping("/deduct")
    public ResponseEntity<PointsResponse> deductPoints(@RequestBody PointsRequest request) {
        return ResponseEntity.ok(toResponse(pointsService.deductPoints(request.getUserId(), request.getPoints())));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<PointsResponse> getPoints(@PathVariable String userId) {
        return ResponseEntity.ok(toResponse(pointsService.getPoints(userId)));
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> getLeaderboard(
            @RequestParam(defaultValue = "10") int top) {
        return ResponseEntity.ok(pointsService.getLeaderboard(top));
    }

    private static PointsResponse toResponse(UserPoints up) {
        return PointsResponse.builder()
                .userId(up.getUserId())
                .points(up.getPoints())
                .level(up.getLevel())
                .lastUpdated(up.getLastUpdated())
                .build();
    }
}
