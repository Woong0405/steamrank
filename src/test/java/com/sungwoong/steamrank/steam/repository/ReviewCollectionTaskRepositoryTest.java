package com.sungwoong.steamrank.steam.repository;

import com.sungwoong.steamrank.steam.entity.ReviewCollectionTask;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:review-task-test",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
class ReviewCollectionTaskRepositoryTest {

    private static final LocalDateTime NOW =
            LocalDateTime.of(2026, 11, 10, 18, 0);

    @Autowired
    private ReviewCollectionTaskRepository repository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void prepareTasks() {
        // 수집 대기: 선택 대상
        insertTask(10, "PENDING", 0, NOW);

        // 4회 실패, 재시도 시각 지남: 선택 대상
        insertTask(20, "FAILED", 4, NOW.minusMinutes(1));

        // 재시도 시각과 현재 시각이 같음: 선택 대상
        insertTask(30, "FAILED", 4, NOW);

        // 아직 재시도 시각 전: 제외
        insertTask(40, "FAILED", 1, NOW.plusMinutes(1));

        // 이미 5회 실패: 제외
        insertTask(50, "FAILED", 5, NOW.minusMinutes(1));

        // 수집 성공: 제외
        insertTask(60, "SUCCESS", 1, NOW.minusMinutes(1));
    }

    @Test
    void 수집가능한작업만게임ID순으로조회한다() {
        List<Integer> appIds = repository.findCollectableTasks(
                        NOW,
                        PageRequest.of(0, 10)
                )
                .stream()
                .map(ReviewCollectionTask::getAppId)
                .toList();

        assertEquals(List.of(10, 20, 30), appIds);
    }

    @Test
    void 요청한개수만큼만조회한다() {
        List<Integer> appIds = repository.findCollectableTasks(
                        NOW,
                        PageRequest.of(0, 2)
                )
                .stream()
                .map(ReviewCollectionTask::getAppId)
                .toList();

        assertEquals(List.of(10, 20), appIds);
    }

    @Test
    void 상태별건수와재시도한도도달건수를집계한다() {
        ReviewCollectionTaskRepository.CollectionCounts counts =
                repository.getCollectionCounts();

        assertEquals(6L, counts.getTotalCount());
        assertEquals(1L, counts.getPendingCount());
        assertEquals(1L, counts.getSuccessCount());
        assertEquals(4L, counts.getFailureCount());
        assertEquals(1L, counts.getExhaustedCount());
    }

    private void insertTask(
            int appId,
            String status,
            int attemptCount,
            LocalDateTime nextAttemptAt
    ) {
        int consecutiveFailureCount =
                "FAILED".equals(status) ? attemptCount : 0;

        entityManager.createNativeQuery("""
            INSERT INTO review_collection_tasks (
                app_id,
                status,
                attempt_count,
                consecutive_failure_count,
                next_attempt_at
            )
            VALUES (
                :appId,
                :status,
                :attemptCount,
                :consecutiveFailureCount,
                :nextAttemptAt
            )
            """)
                .setParameter("appId", appId)
                .setParameter("status", status)
                .setParameter("attemptCount", attemptCount)
                .setParameter(
                        "consecutiveFailureCount",
                        consecutiveFailureCount
                )
                .setParameter("nextAttemptAt", nextAttemptAt)
                .executeUpdate();
    }
}