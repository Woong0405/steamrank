package com.sungwoong.steamrank.steam.repository;

import com.sungwoong.steamrank.steam.entity.SteamApp;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SteamAppRepository
        extends JpaRepository<SteamApp, Integer> {
}