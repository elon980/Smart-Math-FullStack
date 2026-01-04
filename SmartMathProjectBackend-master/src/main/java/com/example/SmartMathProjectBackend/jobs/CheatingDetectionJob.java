package com.example.SmartMathProjectBackend.jobs;

import com.example.SmartMathProjectBackend.services.AnomalyDetectionService;
import com.example.SmartMathProjectBackend.services.UserService;
import com.example.SmartMathProjectBackend.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CheatingDetectionJob {

    private static final Logger logger = LoggerFactory.getLogger(CheatingDetectionJob.class);

    private final AnomalyDetectionService anomalyDetectionService;
    private final UserService userService;

    public CheatingDetectionJob(AnomalyDetectionService anomalyDetectionService, UserService userService) {
        this.anomalyDetectionService = anomalyDetectionService;
        this.userService = userService;
    }

    @Scheduled(fixedRate = Constants.SIX_HOURS)
    public void analyzeAllUsers() {
        try {
            logger.info("Starting cheating detection job");
            userService.getAllUsers().forEach(user -> {
                try {
                    anomalyDetectionService.analyzeUserBehavior(user.getId());
                } catch (Exception e) {
                    logger.error("Error analyzing user behavior for user ID: {}", user.getId(), e);
                }
            });
            logger.info("Cheating detection job completed successfully");
        } catch (Exception e) {
            logger.error("Error during cheating detection job", e);
        }
    }
}