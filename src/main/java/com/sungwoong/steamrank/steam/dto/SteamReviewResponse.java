package com.sungwoong.steamrank.steam.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SteamReviewResponse(
        ReviewResponse response
) {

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
}