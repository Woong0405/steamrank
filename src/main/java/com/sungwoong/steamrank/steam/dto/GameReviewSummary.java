package com.sungwoong.steamrank.steam.dto;

import java.time.LocalDateTime;

public record GameReviewSummary(
        int appId,
        String name,
        long positiveReviews,
        long negativeReviews,
        long totalReviews,
        double positiveRate,
        LocalDateTime collectedAt
) {}