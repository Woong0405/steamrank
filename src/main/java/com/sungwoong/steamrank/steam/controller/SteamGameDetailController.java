package com.sungwoong.steamrank.steam.controller;

import com.sungwoong.steamrank.steam.dto.GameDetailResponse;
import com.sungwoong.steamrank.steam.service.SteamGameDetailService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SteamGameDetailController {

    private final SteamGameDetailService steamGameDetailService;

    public SteamGameDetailController(
            SteamGameDetailService steamGameDetailService
    ) {
        this.steamGameDetailService = steamGameDetailService;
    }

    @GetMapping("/api/steam/apps/{appId}")
    public GameDetailResponse getDetail(
            @PathVariable("appId") int appId
    ) {
        return steamGameDetailService.getDetail(appId);
    }
}