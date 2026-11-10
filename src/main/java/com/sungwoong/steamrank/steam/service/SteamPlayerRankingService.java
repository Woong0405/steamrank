package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.client.SteamApiClient;
import com.sungwoong.steamrank.steam.dto.PlayerRankingResponse;
import com.sungwoong.steamrank.steam.dto.SteamPlayerChartResponse;
import com.sungwoong.steamrank.steam.entity.SteamApp;
import com.sungwoong.steamrank.steam.repository.SteamAppRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SteamPlayerRankingService {

    private final SteamApiClient steamApiClient;
    private final SteamAppRepository steamAppRepository;

    public SteamPlayerRankingService(
            SteamApiClient steamApiClient,
            SteamAppRepository steamAppRepository
    ) {
        this.steamApiClient = steamApiClient;
        this.steamAppRepository = steamAppRepository;
    }

    public PlayerRankingResponse getRankings() {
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