package com.sungwoong.steamrank.steam.controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import com.sungwoong.steamrank.steam.dto.GameReviewSummary;
import com.sungwoong.steamrank.steam.service.SteamService;
import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import com.sungwoong.steamrank.steam.dto.GameRefreshResult;
import com.sungwoong.steamrank.steam.dto.SteamAppListResponse;
import com.sungwoong.steamrank.steam.dto.SteamPlayerChartResponse;

@RestController
public class SteamController {

    private final SteamService steamService;

    public SteamController(SteamService steamService) {
        this.steamService = steamService;
    }

    @GetMapping("/api/steam/reviews/{appId}")
    public GameReviewSummary getReviews(@PathVariable("appId") int appId) {
        return steamService.getReviews(appId);
    }

    @GetMapping("/api/steam/rankings")
    public List<GameReviewSummary> getRankings() {
        return steamService.getRankings();
    }

    @PostMapping("/api/steam/games/{appId}/refresh")
    public GameReviewSummary refreshGame(
            @PathVariable("appId") int appId
    ) {
        return steamService.refreshGame(appId);
    }

    @PostMapping("/api/steam/games/refresh")
    public GameRefreshResult refreshAllGames() {
        return steamService.refreshAllGames();
    }

    @GetMapping("/api/steam/games/{appId}")
    public GameReviewSummary getGame(
            @PathVariable("appId") int appId
    ) {
        return steamService.getGame(appId);
    }

    @GetMapping("/api/steam/apps")
    public List<SteamAppListResponse.SteamApp> getApps() {
        return steamService.getApps();
    }

    @GetMapping("/api/steam/player-rankings")
    public SteamPlayerChartResponse.ChartResponse getPlayerChart() {
        return steamService.getPlayerChart();
    }
}