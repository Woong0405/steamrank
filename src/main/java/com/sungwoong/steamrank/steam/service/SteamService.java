package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.client.SteamApiClient;
import com.sungwoong.steamrank.steam.dto.GameReviewSummary;
import com.sungwoong.steamrank.steam.dto.SteamReviewResponse.ReviewStats;
import org.springframework.stereotype.Service;

@Service
public class SteamService {

    private final SteamApiClient steamApiClient;

    public SteamService(SteamApiClient steamApiClient) {
        this.steamApiClient = steamApiClient;
    }

    public GameReviewSummary getReviews(int appId) {
        ReviewStats stats = steamApiClient.getReviewStats(appId);

        double positiveRate = stats.totalReviews() == 0
                ? 0.0
                : Math.round(
                stats.totalPositive() * 10000.0
                        / stats.totalReviews()
        ) / 100.0;

        return new GameReviewSummary(
                appId,
                "게임 ID: " + appId,
                stats.totalPositive(),
                stats.totalNegative(),
                stats.totalReviews(),
                positiveRate
        );
    }
}
