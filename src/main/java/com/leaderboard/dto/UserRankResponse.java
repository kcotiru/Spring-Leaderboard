package com.leaderboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
public class UserRankResponse {

    private UUID userId;
    private String username;
    private Integer rank;
    private long totalScore;
}


