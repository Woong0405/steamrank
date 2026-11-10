package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.client.SteamApiClient;
import com.sungwoong.steamrank.steam.dto.SteamReviewResponse.ReviewStats;
import com.sungwoong.steamrank.steam.entity.ReviewCollectionTask;
import com.sungwoong.steamrank.steam.repository.ReviewCollectionTaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ReviewCollectionServiceTest {

    @Test
    void 연결실패를기록하고다음실행에서성공할수있다() {
        SteamApiClient apiClient = mock(SteamApiClient.class);

        ReviewCollectionTaskRepository taskRepository =
                mock(ReviewCollectionTaskRepository.class);

        ReviewCollectionStorageService storageService =
                mock(ReviewCollectionStorageService.class);

        ReviewCollectionTask task =
                mock(ReviewCollectionTask.class);

        LocalDateTime attemptedAt =
                LocalDateTime.of(2026, 11, 10, 17, 0);

        when(task.getAppId()).thenReturn(400);

        when(storageService.currentKoreanTime())
                .thenReturn(attemptedAt);

        when(taskRepository.findCollectableTasks(
                any(LocalDateTime.class),
                any(Pageable.class)
        )).thenReturn(List.of(task));

        ReviewStats stats = new ReviewStats(90, 10, 100);

        when(apiClient.getReviewStats(400))
                .thenThrow(new ResourceAccessException("테스트용 연결 실패"))
                .thenReturn(stats);

        ReviewCollectionService service =
                new ReviewCollectionService(
                        apiClient,
                        taskRepository,
                        storageService
                );

        // 첫 실행: 스팀 연결 실패
        ReviewCollectionService.BatchResult failed =
                service.collectBatch();

        assertEquals(1, failed.processedCount());
        assertEquals(0, failed.successCount());
        assertEquals(1, failed.failureCount());
        assertEquals(List.of(400), failed.failedAppIds());

        verify(storageService).saveFailure(
                400,
                attemptedAt,
                "테스트용 연결 실패"
        );

        verify(storageService, never()).saveSuccess(
                anyInt(),
                any(ReviewStats.class),
                any(LocalDateTime.class)
        );

        // 다음 실행: 스팀 연결 복구를 가정
        ReviewCollectionService.BatchResult succeeded =
                service.collectBatch();

        assertEquals(1, succeeded.processedCount());
        assertEquals(1, succeeded.successCount());
        assertEquals(0, succeeded.failureCount());

        verify(storageService).saveSuccess(
                400,
                stats,
                attemptedAt
        );

        verify(storageService, times(1)).saveFailure(
                anyInt(),
                any(LocalDateTime.class),
                anyString()
        );
    }
}