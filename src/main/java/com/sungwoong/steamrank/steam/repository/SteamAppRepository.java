package com.sungwoong.steamrank.steam.repository;

import com.sungwoong.steamrank.steam.entity.SteamApp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SteamAppRepository
        extends JpaRepository<SteamApp, Integer> {

    List<SteamApp> findTop20ByNameContainingIgnoreCaseOrderByNameAscAppIdAsc(
            String keyword
    );
}