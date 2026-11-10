package com.sungwoong.steamrank.steam.scheduler;

import com.sungwoong.steamrank.steam.dto.GameRefreshResult;
import com.sungwoong.steamrank.steam.service.SteamService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;


@Component
@ConditionalOnProperty(
        name = "steam.collection.enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class SteamCollectionScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(SteamCollectionScheduler.class);

    private final SteamService steamService;

    public SteamCollectionScheduler(SteamService steamService) {
        this.steamService = steamService;
    }

    @Scheduled(
            initialDelay = 30000,
            fixedDelayString = "${steam.collection.fixed-delay-ms:3600000}"
    )
    public void collectGames() {
        log.info("자동 게임 수집 시작");

        try {
            GameRefreshResult result = steamService.refreshAllGames();

            log.info(
                    "자동 게임 수집 종료: 전체={}, 성공={}, 실패={}, 실패 ID={}",
                    result.totalCount(),
                    result.successCount(),
                    result.failureCount(),
                    result.failedAppIds()
            );
        } catch (RuntimeException exception) {
            log.error("자동 게임 수집 작업 실패", exception);
        }
    }
}