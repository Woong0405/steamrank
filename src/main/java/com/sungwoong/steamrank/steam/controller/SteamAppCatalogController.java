package com.sungwoong.steamrank.steam.controller;

import com.sungwoong.steamrank.steam.service.SteamAppCatalogService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SteamAppCatalogController {

    private final SteamAppCatalogService steamAppCatalogService;

    public SteamAppCatalogController(
            SteamAppCatalogService steamAppCatalogService
    ) {
        this.steamAppCatalogService = steamAppCatalogService;
    }

    @PostMapping("/api/steam/apps/collect")
    public CatalogCollectionResult collectApps() {
        long totalCount = steamAppCatalogService.collectAllApps();

        return new CatalogCollectionResult(totalCount);
    }

    public record CatalogCollectionResult(
            long totalCount
    ) {}
}