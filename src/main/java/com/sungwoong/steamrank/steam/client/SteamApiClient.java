package com.sungwoong.steamrank.steam.client;

import com.sungwoong.steamrank.steam.dto.SteamReviewResponse;
import com.sungwoong.steamrank.steam.dto.SteamReviewResponse.ReviewStats;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import com.sungwoong.steamrank.steam.dto.SteamAppListResponse;
import java.util.List;
import com.sungwoong.steamrank.steam.dto.SteamPlayerChartResponse;

@Component
public class SteamApiClient {

    private final RestClient restClient =
            RestClient.create("https://api.steampowered.com");

    private final String apiKey;

    public SteamApiClient(@Value("${STEAM_API_KEY}") String apiKey) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("STEAM_API_KEY가 비어 있습니다.");
        }

        this.apiKey = apiKey;
    }

    public ReviewStats getReviewStats(int appId) {
        String inputJson = """
                {
                    "appid": %d,
                    "languages": ["all"],
                    "num_per_page": 1,
                    "filter": 0,
                    "day_range": 0,
                    "review_type": 0,
                    "purchase_type": 1,
                    "filter_offtopic_activity": true
                }
                """.formatted(appId);

        SteamReviewResponse result = restClient.get()
                .uri(builder -> builder
                        .path("/IUserReviewsService/GetAppReviews/v1/")
                        .queryParam("input_json", "{input}")
                        .build(inputJson))
                .retrieve()
                .body(SteamReviewResponse.class);

        if (result == null
                || result.response() == null
                || result.response().querySummary() == null) {
            throw new IllegalStateException("스팀 리뷰 통계가 없습니다.");
        }

        return result.response().querySummary();
    }

    public String getAppName(int appId) {
        if (appId <= 0) {
            throw new IllegalArgumentException("게임 ID는 양수여야 합니다.");
        }

        String inputJson = """
                {
                    "include_games": true,
                    "last_appid": %d,
                    "max_results": 1
                }
                """.formatted(appId - 1);

        SteamAppListResponse result = restClient.get()
                .uri(builder -> builder
                        .path("/IStoreService/GetAppList/v1/")
                        .queryParam("input_json", "{input}")
                        .build(inputJson))
                .header("x-webapi-key", apiKey)
                .retrieve()
                .body(SteamAppListResponse.class);

        if (result == null
                || result.response() == null
                || result.response().apps() == null) {
            throw new IllegalStateException("스팀 게임 목록 응답이 없습니다.");
        }

        return result.response().apps().stream()
                .filter(app -> app.appId() == appId)
                .map(app -> app.name())
                .filter(name -> name != null && !name.isBlank())
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "게임 이름을 찾을 수 없습니다. 게임 ID: " + appId
                        )
                );
    }

    public List<SteamAppListResponse.SteamApp> getApps() {
        String inputJson = """
            {
                "include_games": true,
                "include_dlc": false,
                "include_software": false,
                "include_videos": false,
                "include_hardware": false,
                "last_appid": 0,
                "max_results": 20
            }
            """;

        SteamAppListResponse result = restClient.get()
                .uri(builder -> builder
                        .path("/IStoreService/GetAppList/v1/")
                        .queryParam("input_json", "{input}")
                        .build(inputJson))
                .header("x-webapi-key", apiKey)
                .retrieve()
                .body(SteamAppListResponse.class);

        if (result == null
                || result.response() == null
                || result.response().apps() == null) {
            throw new IllegalStateException("스팀 게임 목록을 가져오지 못했습니다.");
        }

        return result.response().apps();
    }

    public SteamPlayerChartResponse.ChartResponse getPlayerChart() {
        SteamPlayerChartResponse result = restClient.get()
                .uri("/ISteamChartsService/GetGamesByConcurrentPlayers/v1/")
                .retrieve()
                .body(SteamPlayerChartResponse.class);

        if (result == null
                || result.response() == null
                || result.response().ranks() == null
                || result.response().ranks().isEmpty()) {
            throw new IllegalStateException(
                    "스팀 동시 접속자 순위를 가져오지 못했습니다."
            );
        }

        return result.response();
    }
}