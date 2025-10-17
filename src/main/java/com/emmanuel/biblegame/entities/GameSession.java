package com.emmanuel.biblegame.entities;

import com.emmanuel.biblegame.enums.Difficulty;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@Entity
public class GameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private int score;

    @CreationTimestamp
    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    private int totalQuestion;

    private int correctAnswerCount;

    private int remainingLives;


    private int incorrectAnswerCount;

    private int notAnsweredCount;

    @ElementCollection
    private List<Integer> orderQuestion;

    private boolean finished;

    private int currentIndex;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;


}
