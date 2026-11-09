package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.client.SteamApiClient;
import com.sungwoong.steamrank.steam.dto.GameReviewSummary;
import com.sungwoong.steamrank.steam.dto.SteamReviewResponse.ReviewStats;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.sungwoong.steamrank.steam.entity.Game;
import com.sungwoong.steamrank.steam.repository.GameRepository;

@Service
public class SteamService {

    private final SteamApiClient steamApiClient;
    private final GameRepository gameRepository;

    public SteamService(
            SteamApiClient steamApiClient,
            GameRepository gameRepository
    ) {
        this.steamApiClient = steamApiClient;
        this.gameRepository = gameRepository;
    }

    public GameReviewSummary getReviews(int appId) {
        if (appId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "게임 ID는 양수여야 합니다."
            );
        }
        ReviewStats stats = steamApiClient.getReviewStats(appId);

        double positiveRate = stats.totalReviews() == 0
                ? 0.0
                : Math.round(
                stats.totalPositive() * 10000.0
                        / stats.totalReviews()
        ) / 100.0;

        return new GameReviewSummary(
                appId,
                steamApiClient.getAppName(appId),
                stats.totalPositive(),
                stats.totalNegative(),
                stats.totalReviews(),
                positiveRate
        );
    }

    public List<GameReviewSummary> getRankings() {
        return List.of(
                        getReviews(620),
                        getReviews(570),
                        getReviews(730)
                ).stream()
                .sorted(
                        Comparator.comparingDouble(
                                GameReviewSummary::positiveRate
                        ).reversed()
                )
                .toList();
    }
    public GameReviewSummary refreshGame(int appId) {
        GameReviewSummary summary = getReviews(appId);

        Game game = new Game(
                summary.appId(),
                summary.name(),
                summary.positiveReviews(),
                summary.negativeReviews(),
                summary.totalReviews()
        );

        gameRepository.save(game);

        return summary;
    }
}
