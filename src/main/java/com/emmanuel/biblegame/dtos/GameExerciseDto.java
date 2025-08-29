package com.emmanuel.biblegame.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameExerciseDto {
    private String answer;
    private long idSession;
    private long idBibleExercise;
    private boolean correctAnswer;
    private boolean notAnswered;
}
