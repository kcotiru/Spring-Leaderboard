package com.leaderboard.controller;

import com.leaderboard.dto.LeaderboardEntry;
import com.leaderboard.dto.UserRankResponse;
import com.leaderboard.service.LeaderboardService;
import com.leaderboard.util.LeaderboardEventEmitter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;
    private final LeaderboardEventEmitter leaderboardEventEmitter;

    @GetMapping("/global")
    public ResponseEntity<List<LeaderboardEntry>> getGlobalLeaderboard() {
        List<LeaderboardEntry> entries = leaderboardService.getGlobalLeaderboard(50);
        return ResponseEntity.ok(entries);
    }

    @GetMapping("/user/me")
    public ResponseEntity<?> getMyRank(Authentication authentication) {
        if (authentication == null || authentication.getDetails() == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        UUID userId = (UUID) authentication.getDetails();
        try {
            UserRankResponse response = leaderboardService.getUserRank(userId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserRank(@PathVariable("userId") UUID userId) {
        try {
            UserRankResponse response = leaderboardService.getUserRank(userId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamLeaderboard() {
        return leaderboardEventEmitter.createEmitter();
    }
}


