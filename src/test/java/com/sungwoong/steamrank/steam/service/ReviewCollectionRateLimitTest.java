package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.client.SteamApiClient;
import com.sungwoong.steamrank.steam.entity.ReviewCollectionTask;
import com.sungwoong.steamrank.steam.repository.ReviewCollectionTaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ReviewCollectionRateLimitTest {

    @Test
    void 요청제한을받으면배치를중단하고휴식중에는추가요청하지않는다() {
        SteamApiClient apiClient = mock(SteamApiClient.class);

        ReviewCollectionTaskRepository taskRepository =
                mock(ReviewCollectionTaskRepository.class);

        ReviewCollectionStorageService storageService =
                mock(ReviewCollectionStorageService.class);

        ReviewCollectionTask firstTask =
                mock(ReviewCollectionTask.class);

        ReviewCollectionTask secondTask =
                mock(ReviewCollectionTask.class);

        LocalDateTime attemptedAt =
                LocalDateTime.of(2026, 11, 10, 18, 0);

        when(firstTask.getAppId()).thenReturn(400);
        when(secondTask.getAppId()).thenReturn(440);

        when(storageService.currentKoreanTime())
                .thenReturn(attemptedAt);

        when(taskRepository.findCollectableTasks(
                any(LocalDateTime.class),
                any(Pageable.class)
        )).thenReturn(List.of(firstTask, secondTask));

        HttpHeaders headers = new HttpHeaders();
        headers.set("Retry-After", "1800");

        HttpClientErrorException rateLimitException =
                HttpClientErrorException.create(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Too Many Requests",
                        headers,
                        new byte[0],
                        StandardCharsets.UTF_8
                );

        when(apiClient.getReviewStats(400))
                .thenThrow(rateLimitException);

        ReviewCollectionService service =
                new ReviewCollectionService(
                        apiClient,
                        taskRepository,
                        storageService
                );

        // 첫 작업에서 429 발생
        ReviewCollectionService.BatchResult result =
                service.collectBatch();

        assertEquals(2, result.selectedCount());
        assertEquals(1, result.processedCount());
        assertEquals(0, result.successCount());
        assertEquals(1, result.failureCount());
        assertEquals(List.of(400), result.failedAppIds());

        verify(storageService).saveFailure(
                eq(400),
                eq(attemptedAt),
                anyString()
        );

        // 두 번째 게임은 요청하지 않아야 함
        verify(apiClient, never()).getReviewStats(440);

        // 휴식 중 다시 실행하면 429로 거절
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                service::collectBatch
        );

        assertEquals(429, exception.getStatusCode().value());

        // 재실행해도 DB 대상 조회와 스팀 요청 횟수는 늘어나지 않음
        verify(taskRepository, times(1)).findCollectableTasks(
                any(LocalDateTime.class),
                any(Pageable.class)
        );

        verify(apiClient, times(1)).getReviewStats(400);
    }
}