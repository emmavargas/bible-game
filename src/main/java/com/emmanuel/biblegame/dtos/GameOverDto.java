package com.emmanuel.biblegame.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameOverDto {
    private int score;
    private int correctAnswerCount;
    private int incorrectAnswerCount;
    private int notAnsweredCount;
    private String date;

}
