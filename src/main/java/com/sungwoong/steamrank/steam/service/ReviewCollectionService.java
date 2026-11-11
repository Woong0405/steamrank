package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.client.SteamApiClient;
import com.sungwoong.steamrank.steam.dto.SteamReviewResponse.ReviewStats;
import com.sungwoong.steamrank.steam.entity.ReviewCollectionTask;
import com.sungwoong.steamrank.steam.repository.ReviewCollectionTaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ReviewCollectionService {

    private static final Logger log =
            LoggerFactory.getLogger(ReviewCollectionService.class);

    private final SteamApiClient steamApiClient;
    private final ReviewCollectionTaskRepository taskRepository;
    private final ReviewCollectionStorageService storageService;

    private final AtomicBoolean running = new AtomicBoolean(false);

    private volatile Instant cooldownUntil = Instant.EPOCH;

    public ReviewCollectionService(
            SteamApiClient steamApiClient,
            ReviewCollectionTaskRepository taskRepository,
            ReviewCollectionStorageService storageService
    ) {
        this.steamApiClient = steamApiClient;
        this.taskRepository = taskRepository;
        this.storageService = storageService;
    }

    public BatchResult collectBatch() {
        if (!running.compareAndSet(false, true)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이미 리뷰 수집이 실행 중입니다."
            );
        }

        try {
            if (Instant.now().isBefore(cooldownUntil)) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "스팀 요청 제한으로 수집을 쉬고 있습니다."
                );
            }

            return processBatch();
        } finally {
            running.set(false);
        }
    }

    private BatchResult processBatch() {
        LocalDateTime now = storageService.currentKoreanTime();

        List<ReviewCollectionTask> refreshTasks =
                taskRepository.findRefreshableTasks(
                        now.minusHours(24),
                        PageRequest.of(0, 2)
                );

        List<ReviewCollectionTask> collectableTasks =
                taskRepository.findCollectableTasks(
                        now,
                        PageRequest.of(0, 10 - refreshTasks.size())
                );

        List<ReviewCollectionTask> tasks =
                new ArrayList<>(collectableTasks);

        tasks.addAll(refreshTasks);

        int successCount = 0;
        List<Integer> failedAppIds = new ArrayList<>();

        log.info("리뷰 수집 시작: 선택한 작업 {}개", tasks.size());

        for (int index = 0; index < tasks.size(); index++) {
            if (Thread.currentThread().isInterrupted()) {
                break;
            }

            if (index > 0) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            int appId = tasks.get(index).getAppId();
            LocalDateTime attemptedAt =
                    storageService.currentKoreanTime();

            try {
                ReviewStats stats =
                        steamApiClient.getReviewStats(appId);

                storageService.saveSuccess(
                        appId,
                        stats,
                        attemptedAt
                );

                successCount++;

                log.info(
                        "리뷰 수집 성공: appId={}, 전체 리뷰={}",
                        appId,
                        stats.totalReviews()
                );
            } catch (RuntimeException exception) {
                boolean rateLimited =
                        exception instanceof RestClientResponseException response
                                && response.getStatusCode().value() == 429;

                if (rateLimited) {
                    cooldownUntil = calculateCooldownUntil(
                            (RestClientResponseException) exception
                    );

                    log.warn(
                            "스팀 요청 제한: {}까지 리뷰 수집을 쉽니다.",
                            cooldownUntil
                    );
                }

                storageService.saveFailure(
                        appId,
                        attemptedAt,
                        exception.getMessage()
                );

                failedAppIds.add(appId);

                log.warn(
                        "리뷰 수집 실패: appId={}",
                        appId,
                        exception
                );

                if (rateLimited) {
                    break;
                }
            }
        }

        BatchResult result = new BatchResult(
                tasks.size(),
                successCount + failedAppIds.size(),
                successCount,
                failedAppIds.size(),
                List.copyOf(failedAppIds)
        );

        log.info(
                "리뷰 수집 종료: 선택={}, 처리={}, 성공={}, 실패={}",
                result.selectedCount(),
                result.processedCount(),
                result.successCount(),
                result.failureCount()
        );

        return result;
    }

    private Instant calculateCooldownUntil(
            RestClientResponseException exception
    ) {
        Instant now = Instant.now();
        Instant defaultUntil = now.plusSeconds(15 * 60);

        String retryAfter = exception.getResponseHeaders() == null
                ? null
                : exception.getResponseHeaders().getFirst("Retry-After");

        if (retryAfter == null || retryAfter.isBlank()) {
            return defaultUntil;
        }

        Instant requestedUntil;

        try {
            long seconds = Long.parseLong(retryAfter.strip());
            requestedUntil = now.plusSeconds(seconds);
        } catch (RuntimeException numericException) {
            try {
                requestedUntil = ZonedDateTime.parse(
                        retryAfter.strip(),
                        DateTimeFormatter.RFC_1123_DATE_TIME
                ).toInstant();
            } catch (RuntimeException dateException) {
                return defaultUntil;
            }
        }

        return requestedUntil.isAfter(defaultUntil)
                ? requestedUntil
                : defaultUntil;
    }

    public record BatchResult(
            int selectedCount,
            int processedCount,
            int successCount,
            int failureCount,
            List<Integer> failedAppIds
    ) {}
}