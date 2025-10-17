package com.emmanuel.biblegame.dtos.ranking;

public record RankingProfileDto(
        boolean hasScore,
        String difficulty,
        int score
) {
}
