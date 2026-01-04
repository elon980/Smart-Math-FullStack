package com.example.SmartMathProjectBackend.controllers;

import com.example.SmartMathProjectBackend.entities.UserBehavior;
import com.example.SmartMathProjectBackend.entities.dtos.ChartDto;
import com.example.SmartMathProjectBackend.entities.dtos.UserThreadDto;
import com.example.SmartMathProjectBackend.repositories.UserBehaviorRepository;
import com.example.SmartMathProjectBackend.services.ChartDataService;
import com.example.SmartMathProjectBackend.services.UserHistoryService;
import com.example.SmartMathProjectBackend.services.impl.ChartDataServiceImpl;
import com.example.SmartMathProjectBackend.services.impl.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin("*")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserHistoryService userHistoryService;
    private final UserBehaviorRepository userBehaviorRepository;
    private final ChartDataServiceImpl chartDataService;
    private final UserServiceImpl userService;


    @GetMapping("/threads")
    public List<UserThreadDto> getAllUserThreads(@RequestParam String token) {
        return userHistoryService.getAllUserThreads(token);
    }

    @GetMapping("/behaviors")
    public List<UserBehavior> getAllUserBehaviors() {
        return userBehaviorRepository.findAll();
    }

    @GetMapping("/chart-data")
    public ChartDto getChartData() {

        return chartDataService.getChartData();
    }

    @PostMapping("/authority-granting")
    private void authorityGranting(
            @RequestParam String token,
            @RequestParam Long userId,
            @RequestParam boolean isAdmin) {
        userService.authorityGranting(token, userId, isAdmin);
    }
}