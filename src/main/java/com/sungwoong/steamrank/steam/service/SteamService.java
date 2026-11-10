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
import java.time.LocalDateTime;
import java.time.ZoneId;
import com.sungwoong.steamrank.steam.dto.GameRefreshResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.sungwoong.steamrank.steam.dto.SteamAppListResponse;
import java.util.ArrayList;
import com.sungwoong.steamrank.steam.dto.SteamPlayerChartResponse;

@Service
public class SteamService {

    private final SteamApiClient steamApiClient;
    private final GameRepository gameRepository;
    private static final Logger log =
            LoggerFactory.getLogger(SteamService.class);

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
                positiveRate,
                LocalDateTime.now(ZoneId.of("Asia/Seoul"))
        );
    }

    public List<GameReviewSummary> getRankings() {
        return gameRepository.findAll().stream()
                .map(this::toSummary)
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

        Game savedGame = gameRepository.save(game);

        return toSummary(savedGame);
    }

    private GameReviewSummary toSummary(Game game) {
        double positiveRate = game.getTotalReviews() == 0
                ? 0.0
                : Math.round(
                game.getPositiveReviews() * 10000.0
                        / game.getTotalReviews()
        ) / 100.0;

        return new GameReviewSummary(
                game.getAppId(),
                game.getName(),
                game.getPositiveReviews(),
                game.getNegativeReviews(),
                game.getTotalReviews(),
                positiveRate,
                game.getCollectedAt()
        );
    }

    public GameRefreshResult refreshAllGames() {
        List<Integer> appIds = gameRepository.findAll().stream()
                .map(Game::getAppId)
                .sorted()
                .toList();

        int successCount = 0;
        List<Integer> failedAppIds = new ArrayList<>();

        for (Integer appId : appIds) {
            try {
                refreshGame(appId);
                successCount++;
            } catch (RuntimeException exception) {
                failedAppIds.add(appId);

                log.warn(
                        "게임 갱신 실패: appId={}",
                        appId,
                        exception
                );
            }
        }

        return new GameRefreshResult(
                appIds.size(),
                successCount,
                failedAppIds.size(),
                List.copyOf(failedAppIds)
        );
    }

    public GameReviewSummary getGame(int appId) {
        if (appId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "게임 ID는 양수여야 합니다."
            );
        }

        Game game = gameRepository.findById(appId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "저장된 게임이 없습니다. 게임 ID: " + appId
                        )
                );

        return toSummary(game);
    }

    public List<SteamAppListResponse.SteamApp> getApps() {
        return steamApiClient.getApps();
    }

    public SteamPlayerChartResponse.ChartResponse getPlayerChart() {
        return steamApiClient.getPlayerChart();
    }
}
