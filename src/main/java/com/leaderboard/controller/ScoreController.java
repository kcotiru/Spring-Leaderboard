package com.leaderboard.controller;

import com.leaderboard.dto.SubmitScoreRequest;
import com.leaderboard.entity.ScoreSubmission;
import com.leaderboard.service.ScoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/scores")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    @PostMapping("/submit")
    public ResponseEntity<?> submitScore(@Valid @RequestBody SubmitScoreRequest request,
                                         Authentication authentication) {
        if (authentication == null || authentication.getDetails() == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        UUID userId = (UUID) authentication.getDetails();
        try {
            ScoreSubmission submission = scoreService.submitScore(userId, request);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Score submitted");
            response.put("submissionId", submission.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}


