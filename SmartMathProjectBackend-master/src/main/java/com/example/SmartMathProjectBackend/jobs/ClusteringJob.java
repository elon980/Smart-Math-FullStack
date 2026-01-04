package com.example.SmartMathProjectBackend.jobs;

import com.example.SmartMathProjectBackend.services.ClusteringService;
import com.example.SmartMathProjectBackend.utils.Constants;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ClusteringJob {


    private final ClusteringService clusteringService;

    public ClusteringJob(ClusteringService clusteringService) {
        this.clusteringService = clusteringService;
    }

    @Scheduled(cron = Constants.CLUSTERING_JOB_TIME)
    public void runClustering() {
        try {
            System.out.println("clustering job started");
            clusteringService.updateUserClusters();
            System.out.println("clustering job done");
        } catch (Exception e) {
            System.out.println("clustering job failed");
        }
    }
}