package com.leaderboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
public class LeaderboardEntry {

    private long rank;
    private UUID userId;
    private String username;
    private long totalScore;
}


