package com.emmanuel.biblegame.repositories;

import com.emmanuel.biblegame.entities.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
}
