package com.emmanuel.biblegame.dtos;

import com.emmanuel.biblegame.enums.Difficulty;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class GameResponseDto {

    private long idSession;

    private boolean finished;

    private Difficulty difficulty;

    private int score;

    private int lives;

    int currentIndex;

    private int totalQuestion;

    private boolean Correct;

    private String correctAnswer;

    private QuestionDto questionDto;

    private GameOverDto gameOverDto;
}
