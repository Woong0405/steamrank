package com.sungwoong.steamrank.steam.repository;

import com.sungwoong.steamrank.steam.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Integer> {
}