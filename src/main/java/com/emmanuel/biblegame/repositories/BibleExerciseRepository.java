package com.emmanuel.biblegame.repositories;

import com.emmanuel.biblegame.entities.BibleExercise;
import com.emmanuel.biblegame.enums.Difficulty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BibleExerciseRepository extends JpaRepository<BibleExercise, Long> {

    List<BibleExercise> findAllByDifficulty(Difficulty difficulty);
}
