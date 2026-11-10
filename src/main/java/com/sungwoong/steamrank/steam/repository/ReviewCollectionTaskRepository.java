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
                   AND task.attemptCount < 5
                   AND task.nextAttemptAt <= :now
               )
            ORDER BY task.appId ASC
            """)
    List<ReviewCollectionTask> findCollectableTasks(
            @Param("now") LocalDateTime now,
            Pageable pageable
    );
}