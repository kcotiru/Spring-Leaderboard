package com.leaderboard.service;

import com.leaderboard.dto.SubmitScoreRequest;
import com.leaderboard.entity.Game;
import com.leaderboard.entity.ScoreSubmission;
import com.leaderboard.repository.GameRepository;
import com.leaderboard.repository.ScoreSubmissionRepository;
import com.leaderboard.util.LeaderboardEventEmitter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScoreService {

    private final GameRepository gameRepository;
    private final ScoreSubmissionRepository scoreSubmissionRepository;
    private final LeaderboardEventEmitter leaderboardEventEmitter;

    @Transactional
    public ScoreSubmission submitScore(UUID userId, SubmitScoreRequest request) {
        if ((request.getGameId() == null && (request.getGameName() == null || request.getGameName().isBlank()))
                || (request.getGameId() != null && request.getGameName() != null && !request.getGameName().isBlank())) {
            throw new IllegalArgumentException("Provide either gameId or gameName, but not both");
        }

        Game game;
        if (request.getGameId() != null) {
            game = gameRepository.findById(request.getGameId())
                    .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        } else {
            String name = request.getGameName().trim();
            Optional<Game> existing = gameRepository.findByName(name);
            game = existing.orElseGet(() -> gameRepository.save(Game.builder().name(name).build()));
        }

        ScoreSubmission submission = ScoreSubmission.builder()
                .userId(userId)
                .gameId(game.getId())
                .score(request.getScore())
                .build();

        ScoreSubmission saved = scoreSubmissionRepository.save(submission);
        leaderboardEventEmitter.broadcastUpdate();
        return saved;
    }
}


