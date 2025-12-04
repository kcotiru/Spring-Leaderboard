package com.leaderboard.repository;

import com.leaderboard.entity.ScoreSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ScoreSubmissionRepository extends JpaRepository<ScoreSubmission, Long> {

    @Query(value = "SELECT COALESCE(SUM(score), 0) FROM score_submissions WHERE user_id = :userId", nativeQuery = true)
    Long sumScoreByUser(@Param("userId") UUID userId);

    @Query(value = """
            SELECT user_id, SUM(score) AS total_score
            FROM score_submissions
            GROUP BY user_id
            ORDER BY total_score DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findTopUsersGlobal(@Param("limit") int limit);

    @Query(value = """
            SELECT user_id, SUM(score) AS total_score
            FROM score_submissions
            WHERE created_at BETWEEN :from AND :to
            GROUP BY user_id
            ORDER BY total_score DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findTopUsersInRange(@Param("from") Instant from,
                                       @Param("to") Instant to,
                                       @Param("limit") int limit);

    @Query(value = """
            SELECT rank FROM (
                SELECT user_id,
                       RANK() OVER (ORDER BY SUM(score) DESC) AS rank
                FROM score_submissions
                GROUP BY user_id
            ) ranked
            WHERE ranked.user_id = CAST(:userId AS UUID)
            """, nativeQuery = true)
    Integer findUserRank(@Param("userId") String userId);
}


