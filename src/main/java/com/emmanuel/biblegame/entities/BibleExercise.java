package com.emmanuel.biblegame.entities;

import com.emmanuel.biblegame.enums.Difficulty;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class BibleExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String question;

    private String answer;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    private String bibleVerseAnswer;

    private String bibleVersion;

    private String hint;


    public BibleExercise() {
    }

}
