package com.sungwoong.steamrank.steam.repository;

import com.sungwoong.steamrank.steam.entity.ReviewCollectionTask;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReviewCollectionTaskRepository
        extends JpaRepository<ReviewCollectionTask, Integer> {

    @Query("""
            SELECT task
            FROM ReviewCollectionTask task
            WHERE task.status = 'PENDING'
               OR (
                   task.status = 'FAILED'
                   AND task.consecutiveFailureCount < 5
                   AND task.nextAttemptAt <= :now
               )
            ORDER BY task.appId ASC
            """)
    List<ReviewCollectionTask> findCollectableTasks(
            @Param("now") LocalDateTime now,
            Pageable pageable
    );

    @Query("""
        SELECT task
        FROM ReviewCollectionTask task
        WHERE task.status = 'SUCCESS'
          AND task.lastAttemptAt <= :refreshBefore
        ORDER BY task.lastAttemptAt ASC, task.appId ASC
        """)
    List<ReviewCollectionTask> findRefreshableTasks(
            @Param("refreshBefore") LocalDateTime refreshBefore,
            Pageable pageable
    );

    @Query("""
            SELECT
                COUNT(task) AS totalCount,
                COALESCE(SUM(
                    CASE WHEN task.status = 'PENDING' THEN 1 ELSE 0 END
                ), 0) AS pendingCount,
                COALESCE(SUM(
                    CASE WHEN task.status = 'SUCCESS' THEN 1 ELSE 0 END
                ), 0) AS successCount,
                COALESCE(SUM(
                    CASE WHEN task.status = 'FAILED' THEN 1 ELSE 0 END
                ), 0) AS failureCount,
                COALESCE(SUM(
                    CASE
                        WHEN task.status = 'FAILED'
                             AND task.consecutiveFailureCount >= 5
                        THEN 1
                        ELSE 0
                    END
                ), 0) AS exhaustedCount
            FROM ReviewCollectionTask task
            """)
    CollectionCounts getCollectionCounts();

    interface CollectionCounts {

        long getTotalCount();

        long getPendingCount();

        long getSuccessCount();

        long getFailureCount();

        long getExhaustedCount();
    }
}