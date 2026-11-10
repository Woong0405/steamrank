package com.sungwoong.steamrank.steam.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReviewCollectionTaskTest {

    @Test
    void 실패횟수에따라재시도간격이늘어나고최대60분으로제한된다() {
        ReviewCollectionTask task = new ReviewCollectionTask();

        LocalDateTime attemptedAt =
                LocalDateTime.of(2026, 11, 10, 17, 0);

        long[] expectedDelays = {5, 10, 20, 40, 60, 60};

        for (int index = 0; index < expectedDelays.length; index++) {
            task.markFailure(attemptedAt, "테스트 오류");

            assertEquals("FAILED", task.getStatus());
            assertEquals(index + 1, task.getAttemptCount());
            assertEquals(attemptedAt, task.getLastAttemptAt());
            assertEquals(
                    attemptedAt.plusMinutes(expectedDelays[index]),
                    task.getNextAttemptAt()
            );
            assertEquals("테스트 오류", task.getLastError());

            attemptedAt = task.getNextAttemptAt();
        }
    }

    @Test
    void 실패후성공하면오류와재시도시각이초기화된다() {
        ReviewCollectionTask task = new ReviewCollectionTask();

        LocalDateTime failedAt =
                LocalDateTime.of(2026, 11, 10, 17, 0);

        LocalDateTime succeededAt = failedAt.plusMinutes(5);

        task.markFailure(failedAt, "연결 실패");
        task.markSuccess(succeededAt);

        assertEquals("SUCCESS", task.getStatus());
        assertEquals(2, task.getAttemptCount());
        assertEquals(succeededAt, task.getLastAttemptAt());
        assertNull(task.getNextAttemptAt());
        assertNull(task.getLastError());
    }

    @Test
    void 긴오류메시지는1000자로제한된다() {
        ReviewCollectionTask task = new ReviewCollectionTask();

        task.markFailure(
                LocalDateTime.of(2026, 11, 10, 17, 0),
                "가".repeat(1200)
        );

        assertEquals(1000, task.getLastError().length());
    }

    @Test
    void 오류메시지가없으면기본메시지를저장한다() {
        ReviewCollectionTask task = new ReviewCollectionTask();

        task.markFailure(
                LocalDateTime.of(2026, 11, 10, 17, 0),
                null
        );

        assertEquals(
                "원인을 확인할 수 없는 수집 오류",
                task.getLastError()
        );
    }
}