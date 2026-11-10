package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.repository.ReviewCollectionTaskRepository;
import org.springframework.stereotype.Service;

@Service
public class ReviewCollectionStatusService {

    private final ReviewCollectionTaskRepository taskRepository;

    public ReviewCollectionStatusService(
            ReviewCollectionTaskRepository taskRepository
    ) {
        this.taskRepository = taskRepository;
    }

    public CollectionStatus getStatus() {
        ReviewCollectionTaskRepository.CollectionCounts counts =
                taskRepository.getCollectionCounts();

        return new CollectionStatus(
                counts.getTotalCount(),
                counts.getPendingCount(),
                counts.getSuccessCount(),
                counts.getFailureCount(),
                counts.getExhaustedCount()
        );
    }

    public record CollectionStatus(
            long totalCount,
            long pendingCount,
            long successCount,
            long failureCount,
            long exhaustedCount
    ) {}
}