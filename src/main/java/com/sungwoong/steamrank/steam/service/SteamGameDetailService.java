package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.dto.GameDetailResponse;
import com.sungwoong.steamrank.steam.dto.PlayerRankingResponse;
import com.sungwoong.steamrank.steam.entity.Game;
import com.sungwoong.steamrank.steam.entity.SteamApp;
import com.sungwoong.steamrank.steam.repository.GameRepository;
import com.sungwoong.steamrank.steam.repository.SteamAppRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SteamGameDetailService {

    private final GameRepository gameRepository;
    private final SteamAppRepository steamAppRepository;
    private final SteamPlayerRankingService playerRankingService;

    public SteamGameDetailService(
            GameRepository gameRepository,
            SteamAppRepository steamAppRepository,
            SteamPlayerRankingService playerRankingService
    ) {
        this.gameRepository = gameRepository;
        this.steamAppRepository = steamAppRepository;
        this.playerRankingService = playerRankingService;
    }

    public GameDetailResponse getDetail(int appId) {
        if (appId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "게임 ID는 양수여야 합니다."
            );
        }

        Game game = gameRepository.findById(appId).orElse(null);

        if (game != null) {
            return new GameDetailResponse(
                    appId,
                    game.getName(),
                    createStoreUrl(appId),
                    toReviewSummary(game),
                    findPlayerInfo(appId)
            );
        }

        SteamApp app = steamAppRepository.findById(appId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "게임을 찾을 수 없습니다. 게임 ID: " + appId
                ));

        return new GameDetailResponse(
                appId,
                app.getName(),
                createStoreUrl(appId),
                null,
                findPlayerInfo(appId)
        );
    }

    private GameDetailResponse.PlayerInfo findPlayerInfo(int appId) {
        PlayerRankingResponse chart;

        try {
            chart = playerRankingService.getRankings();
        } catch (ResponseStatusException exception) {
            if (exception.getStatusCode().value() != 503) {
                throw exception;
            }

            return new GameDetailResponse.PlayerInfo(
                    "UNAVAILABLE",
                    null,
                    null,
                    null
            );
        }

        return chart.ranks().stream()
                .filter(entry -> entry.appId() == appId)
                .findFirst()
                .map(entry -> new GameDetailResponse.PlayerInfo(
                        "AVAILABLE",
                        entry.rank(),
                        entry.currentPlayers(),
                        chart.updatedAt()
                ))
                .orElseGet(() -> new GameDetailResponse.PlayerInfo(
                        "NOT_IN_TOP_100",
                        null,
                        null,
                        chart.updatedAt()
                ));
    }

    private GameDetailResponse.ReviewSummary toReviewSummary(Game game) {
        double positiveRate = game.getTotalReviews() == 0
                ? 0.0
                : Math.round(
                game.getPositiveReviews() * 10000.0
                        / game.getTotalReviews()
        ) / 100.0;

        return new GameDetailResponse.ReviewSummary(
                game.getPositiveReviews(),
                game.getNegativeReviews(),
                game.getTotalReviews(),
                positiveRate,
                game.getCollectedAt()
        );
    }

    private String createStoreUrl(int appId) {
        return "https://store.steampowered.com/app/" + appId + "/";
    }
}