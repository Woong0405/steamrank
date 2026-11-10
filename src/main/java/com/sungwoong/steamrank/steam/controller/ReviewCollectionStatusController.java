package com.sungwoong.steamrank.steam.controller;

import com.sungwoong.steamrank.steam.service.ReviewCollectionStatusService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewCollectionStatusController {

    private final ReviewCollectionStatusService statusService;

    public ReviewCollectionStatusController(
            ReviewCollectionStatusService statusService
    ) {
        this.statusService = statusService;
    }

    @GetMapping("/api/steam/reviews/collection-status")
    public ReviewCollectionStatusService.CollectionStatus getStatus() {
        return statusService.getStatus();
    }
}