package com.sungwoong.steamrank.steam.controller;

import com.sungwoong.steamrank.steam.dto.GameReviewSummary;
import com.sungwoong.steamrank.steam.dto.PlayerRankingResponse;
import com.sungwoong.steamrank.steam.service.SteamPlayerRankingService;
import com.sungwoong.steamrank.steam.service.SteamService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SteamController {

    private final SteamService steamService;
    private final SteamPlayerRankingService steamPlayerRankingService;

    public SteamController(
            SteamService steamService,
            SteamPlayerRankingService steamPlayerRankingService
    ) {
        this.steamService = steamService;
        this.steamPlayerRankingService = steamPlayerRankingService;
    }

    @GetMapping("/api/steam/reviews/{appId}")
    public GameReviewSummary getReviews(
            @PathVariable("appId") int appId
    ) {
        return steamService.getGame(appId);
    }

    @GetMapping("/api/steam/rankings")
    public List<GameReviewSummary> getRankings() {
        return steamService.getRankings();
    }

    @GetMapping("/api/steam/games/{appId}")
    public GameReviewSummary getGame(
            @PathVariable("appId") int appId
    ) {
        return steamService.getGame(appId);
    }

    @GetMapping("/api/steam/player-rankings")
    public PlayerRankingResponse getPlayerChart() {
        return steamPlayerRankingService.getRankings();
    }
}