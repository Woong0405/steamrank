package com.sungwoong.steamrank.steam.dto;

public record GameReviewSummary(
        int appId,
        String name,
        long positiveReviews,
        long negativeReviews,
        long totalReviews,
        double positiveRate
) {}