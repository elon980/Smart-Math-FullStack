package com.example.SmartMathProjectBackend.controllers;

import com.example.SmartMathProjectBackend.entities.dtos.TopicStatsDto;
import com.example.SmartMathProjectBackend.services.impl.UserHistoryServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/user/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final UserHistoryServiceImpl userHistoryService;

    @GetMapping("/stats/topics-rank")
    public ResponseEntity<List<TopicStatsDto>> getTopExpertises(
            @RequestParam(required = false) String token) {

        if (token != null && !token.isEmpty()) {
            return ResponseEntity.ok(userHistoryService.getUserTopicStatsByToken(token));
        } else {
            return ResponseEntity.ok(userHistoryService.getAllUsersTopicStats());
        }
    }




}
