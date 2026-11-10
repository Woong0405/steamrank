package com.sungwoong.steamrank.steam.controller;

import com.sungwoong.steamrank.steam.service.SteamReviewRankingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SteamReviewRankingController {

    private final SteamReviewRankingService rankingService;

    public SteamReviewRankingController(
            SteamReviewRankingService rankingService
    ) {
        this.rankingService = rankingService;
    }

    @GetMapping("/api/steam/rankings/paged")
    public SteamReviewRankingService.RankingPage getRankings(
            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @RequestParam(name = "size", defaultValue = "20")
            int size,

            @RequestParam(name = "minReviews", defaultValue = "0")
            long minReviews
    ) {
        return rankingService.getRankings(page, size, minReviews);
    }
}