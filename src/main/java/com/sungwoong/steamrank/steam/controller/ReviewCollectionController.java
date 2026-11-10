package com.sungwoong.steamrank.steam.controller;

import com.sungwoong.steamrank.steam.service.ReviewCollectionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewCollectionController {

    private final ReviewCollectionService reviewCollectionService;

    public ReviewCollectionController(
            ReviewCollectionService reviewCollectionService
    ) {
        this.reviewCollectionService = reviewCollectionService;
    }

    @PostMapping("/api/steam/reviews/collect")
    public ReviewCollectionService.BatchResult collectBatch() {
        return reviewCollectionService.collectBatch();
    }
}