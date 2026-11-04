package com.sungwoong.steamrank.steam.controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import com.sungwoong.steamrank.steam.dto.GameReviewSummary;
import com.sungwoong.steamrank.steam.service.SteamService;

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
}