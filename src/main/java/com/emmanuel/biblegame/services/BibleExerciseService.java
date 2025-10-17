package com.emmanuel.biblegame.services;

import com.emmanuel.biblegame.entities.BibleExercise;
import com.emmanuel.biblegame.repositories.BibleExerciseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BibleExerciseService {

    private final BibleExerciseRepository repository;

    public BibleExerciseService(BibleExerciseRepository repository) {
        this.repository = repository;
    }


    @Transactional
    public BibleExercise save(BibleExercise bibleExercise) {
        repository.save(bibleExercise);
        return bibleExercise;
    }

    public List<BibleExercise> saveAll(List<BibleExercise> bibleExercises) {
        return repository.saveAll(bibleExercises);
    }
}
