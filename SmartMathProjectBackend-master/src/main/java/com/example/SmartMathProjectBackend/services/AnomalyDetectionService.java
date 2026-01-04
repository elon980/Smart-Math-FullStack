package com.example.SmartMathProjectBackend.services;

import com.example.SmartMathProjectBackend.entities.UserHistory;

public interface AnomalyDetectionService {
    boolean detectCheatingBehavior(UserHistory userHistory);
    void analyzeUserBehavior(Long userId);
}
