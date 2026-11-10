package com.sungwoong.steamrank.steam.dto;

import java.time.LocalDateTime;

public record GameDetailResponse(
        int appId,
        String name,
        String storeUrl,
        ReviewSummary reviews
) {

    public record ReviewSummary(
            long positiveReviews,
            long negativeReviews,
            long totalReviews,
            double positiveRate,
            LocalDateTime collectedAt
    ) {}
}