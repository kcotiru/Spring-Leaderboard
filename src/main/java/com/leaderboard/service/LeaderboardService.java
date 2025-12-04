package com.leaderboard.service;

import com.leaderboard.dto.LeaderboardEntry;
import com.leaderboard.dto.UserRankResponse;
import com.leaderboard.entity.AppUser;
import com.leaderboard.repository.AppUserRepository;
import com.leaderboard.repository.ScoreSubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final ScoreSubmissionRepository scoreSubmissionRepository;
    private final AppUserRepository appUserRepository;

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getGlobalLeaderboard(int limit) {
        List<Object[]> rows = scoreSubmissionRepository.findTopUsersGlobal(limit);
        List<LeaderboardEntry> result = new ArrayList<>();
        long rank = 1;
        for (Object[] row : rows) {
            UUID userId = (UUID) row[0];
            long totalScore = convertToLong(row[1]);
            Optional<AppUser> userOpt = appUserRepository.findById(userId);
            String username = userOpt.map(AppUser::getUsername).orElse("unknown");
            result.add(LeaderboardEntry.builder()
                    .rank(rank++)
                    .userId(userId)
                    .username(username)
                    .totalScore(totalScore)
                    .build());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public UserRankResponse getUserRank(UUID userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Long totalScore = scoreSubmissionRepository.sumScoreByUser(userId);
        if (totalScore == null) {
            totalScore = 0L;
        }
        Integer rank = scoreSubmissionRepository.findUserRank(userId.toString());
        // If user has no scores, rank will be null - set to a high number to indicate unranked
        if (rank == null) {
            rank = Integer.MAX_VALUE; // or could be null, but using MAX_VALUE to indicate unranked
        }

        return UserRankResponse.builder()
                .userId(userId)
                .username(user.getUsername())
                .rank(rank)
                .totalScore(totalScore)
                .build();
    }

    private long convertToLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Long l) {
            return l;
        }
        if (value instanceof Integer i) {
            return i.longValue();
        }
        if (value instanceof BigDecimal bd) {
            return bd.longValue();
        }
        return Long.parseLong(value.toString());
    }
}


