package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.dto.SteamReviewResponse.ReviewStats;
import com.sungwoong.steamrank.steam.entity.Game;
import com.sungwoong.steamrank.steam.entity.ReviewCollectionTask;
import com.sungwoong.steamrank.steam.entity.SteamApp;
import com.sungwoong.steamrank.steam.repository.GameRepository;
import com.sungwoong.steamrank.steam.repository.ReviewCollectionTaskRepository;
import com.sungwoong.steamrank.steam.repository.SteamAppRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class ReviewCollectionStorageService {

    private final GameRepository gameRepository;
    private final SteamAppRepository steamAppRepository;
    private final ReviewCollectionTaskRepository taskRepository;

    public ReviewCollectionStorageService(
            GameRepository gameRepository,
            SteamAppRepository steamAppRepository,
            ReviewCollectionTaskRepository taskRepository
    ) {
        this.gameRepository = gameRepository;
        this.steamAppRepository = steamAppRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public void saveSuccess(
            int appId,
            ReviewStats stats,
            LocalDateTime attemptedAt
    ) {
        ReviewCollectionTask task = findTask(appId);

        SteamApp app = steamAppRepository.findById(appId)
                .orElseThrow(() -> new IllegalStateException(
                        "게임 목록에 없는 ID입니다: " + appId
                ));

        Game game = new Game(
                appId,
                app.getName(),
                stats.totalPositive(),
                stats.totalNegative(),
                stats.totalReviews()
        );

        gameRepository.save(game);

        task.markSuccess(attemptedAt);
    }

    @Transactional
    public void saveFailure(
            int appId,
            LocalDateTime attemptedAt,
            String errorMessage
    ) {
        ReviewCollectionTask task = findTask(appId);

        task.markFailure(attemptedAt, errorMessage);
    }

    public LocalDateTime currentKoreanTime() {
        return LocalDateTime.now(ZoneId.of("Asia/Seoul"));
    }

    private ReviewCollectionTask findTask(int appId) {
        return taskRepository.findById(appId)
                .orElseThrow(() -> new IllegalStateException(
                        "수집 작업이 없는 게임 ID입니다: " + appId
                ));
    }
}