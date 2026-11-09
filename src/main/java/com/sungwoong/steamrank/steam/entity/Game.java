package com.sungwoong.steamrank.steam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "games")
public class Game {

    @Id
    @Column(name = "app_id")
    private Integer appId;

    @Column(nullable = false, length = 500)
    private String name;

    @Column(name = "positive_reviews", nullable = false)
    private long positiveReviews;

    @Column(name = "negative_reviews", nullable = false)
    private long negativeReviews;

    @Column(name = "total_reviews", nullable = false)
    private long totalReviews;

    @Column(name = "collected_at")
    private LocalDateTime collectedAt;

    protected Game() {
    }

    public Game(
            Integer appId,
            String name,
            long positiveReviews,
            long negativeReviews,
            long totalReviews
    ) {
        this.appId = appId;
        this.name = name;
        this.positiveReviews = positiveReviews;
        this.negativeReviews = negativeReviews;
        this.totalReviews = totalReviews;
        this.collectedAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
    }

    public Integer getAppId() {
        return appId;
    }

    public String getName() {
        return name;
    }

    public long getPositiveReviews() {
        return positiveReviews;
    }

    public long getNegativeReviews() {
        return negativeReviews;
    }

    public long getTotalReviews() {
        return totalReviews;
    }

    public LocalDateTime getCollectedAt() {
        return collectedAt;
    }
}