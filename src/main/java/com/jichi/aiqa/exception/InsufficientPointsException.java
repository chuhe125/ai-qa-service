package com.jichi.aiqa.exception;

public class InsufficientPointsException extends RuntimeException {
    private final String userId;
    private final int currentPoints;
    private final int requiredPoints;

    public InsufficientPointsException(String userId, int currentPoints, int requiredPoints) {
        super("Insufficient points for user " + userId + ": current=" + currentPoints + ", required=" + requiredPoints);
        this.userId = userId;
        this.currentPoints = currentPoints;
        this.requiredPoints = requiredPoints;
    }

    public String getUserId() { return userId; }
    public int getCurrentPoints() { return currentPoints; }
    public int getRequiredPoints() { return requiredPoints; }
}
