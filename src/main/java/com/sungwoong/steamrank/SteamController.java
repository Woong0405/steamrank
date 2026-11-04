package com.sungwoong.steamrank;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
public class SteamController {

    private final RestClient restClient =
            RestClient.create("https://api.steampowered.com");

    @GetMapping("/api/steam/reviews/{appId}")
    public GameReviewSummary getReviews(@PathVariable("appId") int appId) {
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

        ReviewStats stats = result.response().querySummary();

        double positiveRate = stats.totalReviews() == 0
                ? 0.0
                : Math.round(
                stats.totalPositive() * 10000.0
                        / stats.totalReviews()
        ) / 100.0;

        return new GameReviewSummary(
                appId,
                "게임 ID: " + appId,
                stats.totalPositive(),
                stats.totalNegative(),
                stats.totalReviews(),
                positiveRate
        );
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SteamReviewResponse(
            ReviewResponse response
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ReviewResponse(
            @JsonProperty("query_summary")
            ReviewStats querySummary
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ReviewStats(
            @JsonProperty("total_positive")
            long totalPositive,

            @JsonProperty("total_negative")
            long totalNegative,

            @JsonProperty("total_reviews")
            long totalReviews
    ) {}

    public record GameReviewSummary(
            int appId,
            String name,
            long positiveReviews,
            long negativeReviews,
            long totalReviews,
            double positiveRate
    ) {}
}
