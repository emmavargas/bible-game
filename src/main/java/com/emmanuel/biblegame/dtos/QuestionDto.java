package com.emmanuel.biblegame.dtos;

import lombok.Data;

@Data
public class QuestionDto {
    private long idBibleExercise;
    private String question;
    private String bibleVerseAnswer;
    private String bibleVersionL;
    private int answerLength;
    private String hint;
}
