package com.sungwoong.steamrank.steam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "review_collection_tasks")
public class ReviewCollectionTask {

    @Id
    @Column(name = "app_id")
    private Integer appId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "consecutive_failure_count", nullable = false)
    private int consecutiveFailureCount;

    @Column(name = "last_attempt_at")
    private LocalDateTime lastAttemptAt;

    @Column(name = "next_attempt_at")
    private LocalDateTime nextAttemptAt;

    @Column(name = "last_error", length = 1000)
    private String lastError;

    protected ReviewCollectionTask() {
    }

    public void markSuccess(LocalDateTime attemptedAt) {
        status = "SUCCESS";
        attemptCount++;
        consecutiveFailureCount = 0;
        lastAttemptAt = attemptedAt;
        nextAttemptAt = null;
        lastError = null;
    }

    public void markFailure(
            LocalDateTime attemptedAt,
            String errorMessage
    ) {
        status = "FAILED";
        attemptCount++;
        consecutiveFailureCount++;
        lastAttemptAt = attemptedAt;

// 연속 실패 횟수에 따라 5분, 10분, 20분, 40분, 최대 60분 후 재시도
        long retryDelayMinutes =
                5L << Math.min(consecutiveFailureCount - 1, 4);

        nextAttemptAt = attemptedAt.plusMinutes(
                Math.min(retryDelayMinutes, 60)
        );

        String message = errorMessage == null || errorMessage.isBlank()
                ? "원인을 확인할 수 없는 수집 오류"
                : errorMessage;

        lastError = message.substring(
                0,
                Math.min(message.length(), 1000)
        );
    }

    public Integer getAppId() {
        return appId;
    }

    public String getStatus() {
        return status;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public int getConsecutiveFailureCount() {
        return consecutiveFailureCount;
    }

    public LocalDateTime getLastAttemptAt() {
        return lastAttemptAt;
    }

    public LocalDateTime getNextAttemptAt() {
        return nextAttemptAt;
    }

    public String getLastError() {
        return lastError;
    }
}