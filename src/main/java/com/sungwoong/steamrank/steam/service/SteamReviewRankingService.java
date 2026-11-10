package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.dto.GameReviewSummary;
import com.sungwoong.steamrank.steam.entity.Game;
import com.sungwoong.steamrank.steam.repository.GameRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SteamReviewRankingService {

    private final GameRepository gameRepository;

    public SteamReviewRankingService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public RankingPage getRankings(
            int page,
            int size,
            long minReviews
    ) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "페이지 번호는 0 이상이어야 합니다."
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "페이지 크기는 1 이상 100 이하여야 합니다."
            );
        }

        if (minReviews < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "최소 리뷰 수는 0 이상이어야 합니다."
            );
        }

        Page<Game> result = gameRepository.findReviewRankings(
                minReviews,
                PageRequest.of(page, size)
        );

        List<GameReviewSummary> content = result.getContent().stream()
                .map(this::toSummary)
                .toList();

        return new RankingPage(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast(),
                minReviews
        );
    }

    private GameReviewSummary toSummary(Game game) {
        double positiveRate = game.getTotalReviews() == 0
                ? 0.0
                : Math.round(
                game.getPositiveReviews() * 10000.0
                        / game.getTotalReviews()
        ) / 100.0;

        return new GameReviewSummary(
                game.getAppId(),
                game.getName(),
                game.getPositiveReviews(),
                game.getNegativeReviews(),
                game.getTotalReviews(),
                positiveRate,
                game.getCollectedAt()
        );
    }

    public record RankingPage(
            List<GameReviewSummary> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last,
            long minReviews
    ) {}
}