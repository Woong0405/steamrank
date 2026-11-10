package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.client.SteamApiClient;
import com.sungwoong.steamrank.steam.dto.SteamAppListResponse;
import com.sungwoong.steamrank.steam.entity.SteamApp;
import com.sungwoong.steamrank.steam.repository.SteamAppRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SteamAppCatalogService {

    private static final Logger log =
            LoggerFactory.getLogger(SteamAppCatalogService.class);

    private static final int PAGE_SIZE = 10000;

    private final SteamApiClient steamApiClient;
    private final SteamAppRepository steamAppRepository;

    public SteamAppCatalogService(
            SteamApiClient steamApiClient,
            SteamAppRepository steamAppRepository
    ) {
        this.steamApiClient = steamApiClient;
        this.steamAppRepository = steamAppRepository;
    }

    public synchronized long collectAllApps() {
        int lastAppId = 0;
        long processedCount = 0;

        log.info("스팀 전체 게임 목록 수집 시작");

        while (true) {
            List<SteamAppListResponse.SteamApp> apps =
                    steamApiClient.getApps(lastAppId, PAGE_SIZE);

            if (apps.isEmpty()) {
                break;
            }

            int nextLastAppId = apps.stream()
                    .mapToInt(SteamAppListResponse.SteamApp::appId)
                    .max()
                    .orElseThrow();

            if (nextLastAppId <= lastAppId) {
                throw new IllegalStateException(
                        "게임 목록의 마지막 ID가 증가하지 않아 수집을 중단합니다."
                );
            }

            List<SteamApp> entities = apps.stream()
                    .map(app -> new SteamApp(
                            app.appId(),
                            app.name()
                    ))
                    .toList();

            steamAppRepository.saveAll(entities);

            processedCount += entities.size();
            lastAppId = nextLastAppId;

            log.info(
                    "게임 목록 저장 완료: 이번 {}개, 누적 {}개, 마지막 게임 ID {}",
                    entities.size(),
                    processedCount,
                    lastAppId
            );

            if (apps.size() < PAGE_SIZE) {
                break;
            }
        }

        long totalCount = steamAppRepository.count();

        log.info(
                "스팀 전체 게임 목록 수집 완료: 처리 {}개, DB 전체 {}개",
                processedCount,
                totalCount
        );

        return totalCount;
    }
}