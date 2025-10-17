package com.emmanuel.biblegame.dtos.ranking;

public record RankingsProfileDto(
        String username,
        RankingProfileDto easy,
        RankingProfileDto medium,
        RankingProfileDto hard
) {
}
