package com.emmanuel.biblegame.dtos;

import com.emmanuel.biblegame.enums.Difficulty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameSessionStartDto {
    private Difficulty difficulty;
}
