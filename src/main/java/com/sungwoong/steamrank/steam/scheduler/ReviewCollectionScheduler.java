package com.sungwoong.steamrank.steam.scheduler;

import com.sungwoong.steamrank.steam.service.ReviewCollectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@ConditionalOnProperty(
        name = "steam.review-collection.enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class ReviewCollectionScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(ReviewCollectionScheduler.class);

    private final ReviewCollectionService reviewCollectionService;

    public ReviewCollectionScheduler(
            ReviewCollectionService reviewCollectionService
    ) {
        this.reviewCollectionService = reviewCollectionService;
    }

    @Scheduled(
            initialDelay = 30000,
            fixedDelayString = "${steam.review-collection.fixed-delay-ms:30000}"
    )
    public void collectReviews() {
        try {
            reviewCollectionService.collectBatch();
        } catch (ResponseStatusException exception) {
            int status = exception.getStatusCode().value();

            if (status == 409 || status == 429) {
                log.info(
                        "이번 리뷰 자동 수집 건너뜀: {}",
                        exception.getReason()
                );
            } else {
                log.error("리뷰 자동 수집 실패", exception);
            }
        } catch (RuntimeException exception) {
            log.error("리뷰 자동 수집 실패", exception);
        }
    }
}