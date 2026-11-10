package com.sungwoong.steamrank.steam.repository;

import com.sungwoong.steamrank.steam.entity.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GameRepository extends JpaRepository<Game, Integer> {

    @Query(
            value = """
                    SELECT game
                    FROM Game game
                    WHERE game.totalReviews >= :minReviews
                    ORDER BY
                        CASE
                            WHEN game.totalReviews = 0 THEN 0.0
                            ELSE ROUND(
                                game.positiveReviews * 100.0
                                    / game.totalReviews,
                                2
                            )
                        END DESC,
                        game.totalReviews DESC,
                        game.appId ASC
                    """,
            countQuery = """
                    SELECT COUNT(game)
                    FROM Game game
                    WHERE game.totalReviews >= :minReviews
                    """
    )
    Page<Game> findReviewRankings(
            @Param("minReviews") long minReviews,
            Pageable pageable
    );
}