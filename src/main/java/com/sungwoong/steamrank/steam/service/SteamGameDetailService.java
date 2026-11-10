package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.dto.GameDetailResponse;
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

    public SteamGameDetailService(
            GameRepository gameRepository,
            SteamAppRepository steamAppRepository
    ) {
        this.gameRepository = gameRepository;
        this.steamAppRepository = steamAppRepository;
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
                    toReviewSummary(game)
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
                null
        );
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