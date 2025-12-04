package com.leaderboard.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class SubmitScoreRequest {

    private UUID gameId;

    private String gameName;

    @NotNull
    @Min(0)
    private Long score;
}


