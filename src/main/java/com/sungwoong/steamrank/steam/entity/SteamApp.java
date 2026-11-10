package com.sungwoong.steamrank.steam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "steam_apps")
public class SteamApp {

    @Id
    @Column(name = "app_id")
    private Integer appId;

    @Column(nullable = false, length = 500)
    private String name;

    protected SteamApp() {
    }

    public SteamApp(Integer appId, String name) {
        this.appId = appId;
        this.name = name;
    }

    public Integer getAppId() {
        return appId;
    }

    public String getName() {
        return name;
    }
}