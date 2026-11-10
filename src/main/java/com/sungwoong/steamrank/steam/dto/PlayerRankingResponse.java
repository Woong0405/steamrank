package com.sungwoong.steamrank.steam.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record PlayerRankingResponse(
        OffsetDateTime updatedAt,
        List<RankEntry> ranks
) {

    public record RankEntry(
            int rank,
            int appId,
            String name,
            long currentPlayers,
            long peakPlayers
    ) {}
}