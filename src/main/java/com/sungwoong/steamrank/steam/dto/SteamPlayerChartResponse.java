package com.sungwoong.steamrank.steam.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SteamPlayerChartResponse(
        ChartResponse response
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ChartResponse(
            @JsonProperty("last_update")
            long lastUpdate,

            List<ChartEntry> ranks
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ChartEntry(
            int rank,

            @JsonProperty("appid")
            int appId,

            @JsonProperty("concurrent_in_game")
            long currentPlayers,

            @JsonProperty("peak_in_game")
            long peakPlayers
    ) {}
}