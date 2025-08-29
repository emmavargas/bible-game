package com.emmanuel.biblegame.entities;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class GameExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "bible_exercise_id")
    private BibleExercise bibleExercise;

    @ManyToOne
    @JoinColumn(name = "game_session_id")
    private GameSession gameSession;

    private String answer;

    private boolean correctAnswer;

    private boolean notAnswered;

}
