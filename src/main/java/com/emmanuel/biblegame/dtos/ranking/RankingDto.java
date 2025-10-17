package com.emmanuel.biblegame.dtos.ranking;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RankingDto {
    private long id;
    private String username;
    private int score;
    private String date;
    private int position;
}
