package com.sungwoong.steamrank.steam.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SteamAppListResponse(
        AppListResponse response
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AppListResponse(
            List<SteamApp> apps
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SteamApp(
            @JsonProperty("appid")
            int appId,

            String name
    ) {}
}
