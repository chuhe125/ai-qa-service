package com.jichi.aiqa.service;

import com.jichi.aiqa.dto.LeaderboardEntry;
import com.jichi.aiqa.entity.UserPoints;
import com.jichi.aiqa.exception.InsufficientPointsException;
import com.jichi.aiqa.exception.UserNotFoundException;
import com.jichi.aiqa.repository.UserPointsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class UserPointsService {

    private static final int[] LEVEL_THRESHOLDS = {0, 100, 500, 1000, 5000};

    private final UserPointsRepository repository;

    public UserPoints addPoints(String userId, int points) {
        if (points <= 0) {
            throw new IllegalArgumentException("points must be positive");
        }
        UserPoints up = repository.findById(userId)
                .orElse(UserPoints.builder()
                        .userId(userId)
                        .points(0)
                        .level(1)
                        .lastUpdated(LocalDateTime.now())
                        .build());
        up.setPoints(up.getPoints() + points);
        up.setLevel(calculateLevel(up.getPoints()));
        up.setLastUpdated(LocalDateTime.now());
        repository.save(up);
        return up;
    }

    public UserPoints deductPoints(String userId, int points) {
        if (points <= 0) {
            throw new IllegalArgumentException("points must be positive");
        }
        UserPoints up = repository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        if (up.getPoints() < points) {
            throw new InsufficientPointsException(userId, up.getPoints(), points);
        }
        up.setPoints(up.getPoints() - points);
        up.setLevel(calculateLevel(up.getPoints()));
        up.setLastUpdated(LocalDateTime.now());
        repository.save(up);
        return up;
    }

    public UserPoints getPoints(String userId) {
        return repository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    public List<LeaderboardEntry> getLeaderboard(int topN) {
        if (topN <= 0) {
            return List.of();
        }
        if (topN > 100) {
            topN = 100;
        }
        List<UserPoints> list = repository.findTopN(topN);
        AtomicInteger rank = new AtomicInteger(1);
        return list.stream()
                .map(up -> LeaderboardEntry.builder()
                        .rank(rank.getAndIncrement())
                        .userId(up.getUserId())
                        .points(up.getPoints())
                        .level(up.getLevel())
                        .build())
                .toList();
    }

    static int calculateLevel(int points) {
        for (int i = LEVEL_THRESHOLDS.length - 1; i >= 0; i--) {
            if (points >= LEVEL_THRESHOLDS[i]) {
                return i + 1;
            }
        }
        return 1;
    }
}
