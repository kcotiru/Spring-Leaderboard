package com.leaderboard.controller;

import com.leaderboard.dto.ReportEntry;
import com.leaderboard.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportsController {

    private final ReportService reportService;

    @GetMapping("/top")
    public ResponseEntity<?> getTopPlayers(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        if (end.isBefore(start)) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "End date must not be before start date");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        Instant from = start.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant to = end.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusMillis(1);

        List<ReportEntry> entries = reportService.getTopPlayersInRange(from, to, 50);
        return ResponseEntity.ok(entries);
    }
}


