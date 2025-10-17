package com.emmanuel.biblegame.dtos.ranking;

import com.emmanuel.biblegame.enums.Difficulty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RankingRequestDto {
    private Difficulty difficulty;
    private int page;
    private int size;
}
