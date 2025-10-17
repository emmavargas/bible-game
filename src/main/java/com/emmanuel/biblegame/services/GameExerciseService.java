package com.emmanuel.biblegame.services;


import com.emmanuel.biblegame.repositories.BibleExerciseRepository;
import org.springframework.stereotype.Service;

@Service
public class GameExerciseService {
    private final BibleExerciseRepository repository;


    public GameExerciseService(BibleExerciseRepository repository) {
        this.repository = repository;
    }



}
