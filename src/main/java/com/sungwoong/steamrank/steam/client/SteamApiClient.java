package com.sungwoong.steamrank.steam.client;

import com.sungwoong.steamrank.steam.dto.SteamReviewResponse;
import com.sungwoong.steamrank.steam.dto.SteamReviewResponse.ReviewStats;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SteamApiClient {

    private final RestClient restClient =
            RestClient.create("https://api.steampowered.com");

    public ReviewStats getReviewStats(int appId) {
        String inputJson = """
                {
                    "appid": %d,
                    "languages": ["all"],
                    "num_per_page": 1,
                    "review_type": 0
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
}