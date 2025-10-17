package com.emmanuel.biblegame.repositories;

import com.emmanuel.biblegame.entities.GameSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;


public interface GameSessionRepository extends JpaRepository<GameSession, Long> {

    //Page<GameSession> findAllByDifficulty(Difficulty difficulty, Pageable pageable);

    @Query(
            value = "SELECT g.* " +
                    "FROM game_session g " +
                    "INNER JOIN ( " +
                    "    SELECT user_id, MIN(id) AS min_id " +
                    "    FROM game_session " +
                    "    WHERE difficulty = :difficulty " +
                    "      AND score = ( " +
                    "        SELECT MAX(score) " +
                    "        FROM game_session gs2 " +
                    "        WHERE gs2.user_id = game_session.user_id " +
                    "          AND gs2.difficulty = :difficulty " +
                    "    ) " +
                    "    GROUP BY user_id " +
                    ") g2 ON g.user_id = g2.user_id AND g.id = g2.min_id " +
                    "WHERE g.difficulty = :difficulty",
            countQuery = "SELECT COUNT(*) " +
                    "FROM game_session g " +
                    "INNER JOIN ( " +
                    "    SELECT user_id, MIN(id) AS min_id " +
                    "    FROM game_session " +
                    "    WHERE difficulty = :difficulty " +
                    "      AND score = ( " +
                    "        SELECT MAX(score) " +
                    "        FROM game_session gs2 " +
                    "        WHERE gs2.user_id = game_session.user_id " +
                    "          AND gs2.difficulty = :difficulty " +
                    "    ) " +
                    "    GROUP BY user_id " +
                    ") g2 ON g.user_id = g2.user_id AND g.id = g2.min_id " +
                    "WHERE g.difficulty = :difficulty",
            nativeQuery = true
    )
    Page<GameSession> getRankingByDifficulty(@Param("difficulty") String difficulty, Pageable pageable);

    @Query(value = "SELECT g.* FROM game_session g " +
            "WHERE g.difficulty LIKE :difficulty AND g.user_id  = :userId AND g.score = (" +
            "    SELECT MAX(g2.score) FROM game_session g2 " +
            "    WHERE g2.difficulty LIKE :difficulty AND g2.user_id  = :userId" +
            ") " +
            "LIMIT 1",
            nativeQuery = true)
    Optional<GameSession> getRankingUser(@Param("difficulty") String difficulty,
                                         @Param("userId") Long userId);

}
