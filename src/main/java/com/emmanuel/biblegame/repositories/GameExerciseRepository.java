package com.emmanuel.biblegame.repositories;

import com.emmanuel.biblegame.entities.GameExercise;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameExerciseRepository  extends JpaRepository<GameExercise, Long> {
}
