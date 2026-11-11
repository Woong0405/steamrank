package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.client.SteamApiClient;
import com.sungwoong.steamrank.steam.dto.PlayerRankingResponse;
import com.sungwoong.steamrank.steam.dto.SteamPlayerChartResponse;
import com.sungwoong.steamrank.steam.entity.SteamApp;
import com.sungwoong.steamrank.steam.repository.SteamAppRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SteamPlayerRankingService {

    private static final Logger log =
            LoggerFactory.getLogger(SteamPlayerRankingService.class);

    private final SteamApiClient steamApiClient;
    private final SteamAppRepository steamAppRepository;

    private final AtomicReference<PlayerRankingResponse> cachedRankings =
            new AtomicReference<>();
    @Value("${steam.player-ranking.enabled:true}")
    private boolean enabled;

    public SteamPlayerRankingService(
            SteamApiClient steamApiClient,
            SteamAppRepository steamAppRepository
    ) {
        this.steamApiClient = steamApiClient;
        this.steamAppRepository = steamAppRepository;
    }

    public PlayerRankingResponse getRankings() {
        PlayerRankingResponse rankings = cachedRankings.get();

        if (rankings == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "접속자 순위를 준비 중입니다. 잠시 후 다시 시도해주세요."
            );
        }

        return rankings;
    }

    @Scheduled(
            initialDelay = 0,
            fixedDelayString = "${steam.player-ranking.fixed-delay-ms:300000}"
    )
    public void refreshRankings() {
        if (!enabled) {
            return;
        }

        log.info("동시 접속자 순위 갱신 시작");

        try {
            PlayerRankingResponse rankings = fetchRankings();

            cachedRankings.set(rankings);

            log.info(
                    "동시 접속자 순위 갱신 완료: {}개, 데이터 기준 시각 {}",
                    rankings.ranks().size(),
                    rankings.updatedAt()
            );
        } catch (RuntimeException exception) {
            log.error(
                    "동시 접속자 순위 갱신 실패: 기존 정상 데이터 유지, 기존 데이터 존재={}",
                    cachedRankings.get() != null,
                    exception
            );
        }
    }

    private PlayerRankingResponse fetchRankings() {
        SteamPlayerChartResponse.ChartResponse chart =
                steamApiClient.getPlayerChart();

        List<Integer> appIds = chart.ranks().stream()
                .map(SteamPlayerChartResponse.ChartEntry::appId)
                .distinct()
                .toList();

        Map<Integer, SteamApp> appsById =
                steamAppRepository.findAllById(appIds).stream()
                        .collect(Collectors.toMap(
                                SteamApp::getAppId,
                                Function.identity()
                        ));

        List<PlayerRankingResponse.RankEntry> ranks =
                chart.ranks().stream()
                        .map(entry -> {
                            SteamApp app = appsById.get(entry.appId());

                            String name = app == null
                                    ? "게임 ID: " + entry.appId()
                                    : app.getName();

                            return new PlayerRankingResponse.RankEntry(
                                    entry.rank(),
                                    entry.appId(),
                                    name,
                                    entry.currentPlayers(),
                                    entry.peakPlayers()
                            );
                        })
                        .toList();

        OffsetDateTime updatedAt =
                Instant.ofEpochSecond(chart.lastUpdate())
                        .atZone(ZoneId.of("Asia/Seoul"))
                        .toOffsetDateTime();

        return new PlayerRankingResponse(updatedAt, ranks);
    }
}