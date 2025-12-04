package com.leaderboard.service;

import com.leaderboard.dto.ReportEntry;
import com.leaderboard.entity.AppUser;
import com.leaderboard.repository.AppUserRepository;
import com.leaderboard.repository.ScoreSubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ScoreSubmissionRepository scoreSubmissionRepository;
    private final AppUserRepository appUserRepository;

    @Transactional(readOnly = true)
    public List<ReportEntry> getTopPlayersInRange(Instant from, Instant to, int limit) {
        List<Object[]> rows = scoreSubmissionRepository.findTopUsersInRange(from, to, limit);
        List<ReportEntry> result = new ArrayList<>();
        long rank = 1;
        for (Object[] row : rows) {
            UUID userId = (UUID) row[0];
            long totalScore = convertToLong(row[1]);
            Optional<AppUser> userOpt = appUserRepository.findById(userId);
            String username = userOpt.map(AppUser::getUsername).orElse("unknown");
            result.add(ReportEntry.builder()
                    .rank(rank++)
                    .userId(userId)
                    .username(username)
                    .totalScore(totalScore)
                    .build());
        }
        return result;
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


