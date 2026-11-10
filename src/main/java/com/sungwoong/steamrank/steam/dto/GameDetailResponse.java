package com.sungwoong.steamrank.steam.dto;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public record GameDetailResponse(
        int appId,
        String name,
        String storeUrl,
        ReviewSummary reviews,
        PlayerInfo players
) {

    public record ReviewSummary(
            long positiveReviews,
            long negativeReviews,
            long totalReviews,
            double positiveRate,
            LocalDateTime collectedAt
    ) {}

    public record PlayerInfo(
            String status,
            Integer rank,
            Long currentPlayers,
            OffsetDateTime updatedAt
    ) {}
}