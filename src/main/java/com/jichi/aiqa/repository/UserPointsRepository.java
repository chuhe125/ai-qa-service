package com.jichi.aiqa.repository;

import com.jichi.aiqa.entity.UserPoints;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class UserPointsRepository {

    private static final String KEY_PREFIX = "point:user:";
    private static final String LEADERBOARD_KEY = "point:leaderboard";

    private final StringRedisTemplate redisTemplate;

    public void save(UserPoints userPoints) {
        String key = key(userPoints.getUserId());
        redisTemplate.opsForHash().put(key, "points", String.valueOf(userPoints.getPoints()));
        redisTemplate.opsForHash().put(key, "level", String.valueOf(userPoints.getLevel()));
        redisTemplate.opsForHash().put(key, "lastUpdated", userPoints.getLastUpdated().toString());
        redisTemplate.opsForZSet().add(LEADERBOARD_KEY, userPoints.getUserId(), userPoints.getPoints());
    }

    public Optional<UserPoints> findById(String userId) {
        String key = key(userId);
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            return Optional.empty();
        }
        List<Object> values = redisTemplate.opsForHash().multiGet(key, List.of("points", "level", "lastUpdated"));
        if (values.get(0) == null) {
            return Optional.empty();
        }
        return Optional.of(UserPoints.builder()
                .userId(userId)
                .points(Integer.parseInt((String) values.get(0)))
                .level(Integer.parseInt((String) values.get(1)))
                .lastUpdated(LocalDateTime.parse((String) values.get(2)))
                .build());
    }

    public void deleteById(String userId) {
        redisTemplate.delete(key(userId));
        redisTemplate.opsForZSet().remove(LEADERBOARD_KEY, userId);
    }

    public List<UserPoints> findTopN(int n) {
        Set<String> userIds = redisTemplate.opsForZSet().reverseRange(LEADERBOARD_KEY, 0, n - 1);
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        return userIds.stream()
                .map(this::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    private static String key(String userId) {
        return KEY_PREFIX + userId;
    }
}
