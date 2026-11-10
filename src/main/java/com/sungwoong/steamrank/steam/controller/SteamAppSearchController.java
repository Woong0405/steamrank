package com.sungwoong.steamrank.steam.controller;

import com.sungwoong.steamrank.steam.service.SteamAppSearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SteamAppSearchController {

    private final SteamAppSearchService steamAppSearchService;

    public SteamAppSearchController(
            SteamAppSearchService steamAppSearchService
    ) {
        this.steamAppSearchService = steamAppSearchService;
    }

    @GetMapping("/api/steam/apps/search")
    public List<SteamAppSearchService.SearchResult> search(
            @RequestParam(name = "keyword", defaultValue = "")
            String keyword
    ) {
        return steamAppSearchService.search(keyword);
    }
}