package com.example.SmartMathProjectBackend.services;

import com.example.SmartMathProjectBackend.utils.Constants;
import org.springframework.scheduling.annotation.Scheduled;

public interface ClusteringService {
    @Scheduled(cron = Constants.CLUSTERING_JOB_TIME)
    void updateUserClusters();
}
