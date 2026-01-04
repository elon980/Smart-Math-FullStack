package com.example.SmartMathProjectBackend.services.impl;

import com.example.SmartMathProjectBackend.entities.UserBehavior;
import com.example.SmartMathProjectBackend.repositories.UserBehaviorRepository;
import com.example.SmartMathProjectBackend.services.ClusteringService;
import com.example.SmartMathProjectBackend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class ClusteringServiceImpl implements ClusteringService {

    private final UserBehaviorRepository userBehaviorRepository;
    private static final int NUM_CLUSTERS = Constants.NUMBER_OF_CLUSTERS;
    private static final int MAX_ITERATIONS = Constants.CLUSTERING_ITERATIONS;

    @Override
    public void updateUserClusters() {
        List<UserBehavior> behaviors = userBehaviorRepository.findAll();
        if (behaviors.isEmpty()) {
            return;
        }

        List<double[]> dataPoints = new ArrayList<>();
        for (UserBehavior behavior : behaviors) {
            dataPoints.add(new double[]{
                    behavior.getAvgResponseTime() != null ? behavior.getAvgResponseTime() : 0,
                    behavior.getSuccessRateAddSub() != null ? behavior.getSuccessRateAddSub() : 0,
                    behavior.getSuccessRateMultDev() != null ? behavior.getSuccessRateMultDev() : 0,
                    behavior.getSuccessRateEq() != null ? behavior.getSuccessRateEq() : 0,
                    behavior.getAvgStreak() != null ? behavior.getAvgStreak() : 0
            });
        }

        List<double[]> centroids = initializeCentroids(dataPoints);
        int[] assignments = new int[dataPoints.size()];
        for (int iter = 0; iter < MAX_ITERATIONS; iter++) {
            for (int i = 0; i < dataPoints.size(); i++) {
                assignments[i] = findNearestCentroid(dataPoints.get(i), centroids);
            }

            List<double[]> newCentroids = computeNewCentroids(dataPoints, assignments);
            if (centroidsEqual(centroids, newCentroids)) {
                break;
            }
            centroids = newCentroids;
        }

        for (int i = 0; i < behaviors.size(); i++) {
            behaviors.get(i).setClusterId(assignments[i]);
            userBehaviorRepository.save(behaviors.get(i));
        }
    }

    private List<double[]> initializeCentroids(List<double[]> dataPoints) {
        List<double[]> centroids = new ArrayList<>();
        Random random = new Random();
        for (int i = 0; i < NUM_CLUSTERS; i++) {
            centroids.add(dataPoints.get(random.nextInt(dataPoints.size())).clone());
        }
        return centroids;
    }

    private int findNearestCentroid(double[] point, List<double[]> centroids) {
        int nearest = 0;
        double minDistance = Double.MAX_VALUE;
        for (int i = 0; i < centroids.size(); i++) {
            double distance = euclideanDistance(point, centroids.get(i));
            if (distance < minDistance) {
                minDistance = distance;
                nearest = i;
            }
        }
        return nearest;
    }

    private double euclideanDistance(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            sum += Math.pow(a[i] - b[i], 2);
        }
        return Math.sqrt(sum);
    }

    private List<double[]> computeNewCentroids(List<double[]> dataPoints, int[] assignments) {
        List<double[]> newCentroids = new ArrayList<>();
        for (int i = 0; i < NUM_CLUSTERS; i++) {
            double[] centroid = new double[5];
            int count = 0;
            for (int j = 0; j < dataPoints.size(); j++) {
                if (assignments[j] == i) {
                    for (int k = 0; k < centroid.length; k++) {
                        centroid[k] += dataPoints.get(j)[k];
                    }
                    count++;
                }
            }
            if (count > 0) {
                for (int k = 0; k < centroid.length; k++) {
                    centroid[k] /= count;
                }
            }
            newCentroids.add(centroid);
        }
        return newCentroids;
    }

    private boolean centroidsEqual(List<double[]> oldCentroids, List<double[]> newCentroids) {
        for (int i = 0; i < oldCentroids.size(); i++) {
            for (int j = 0; j < oldCentroids.get(i).length; j++) {
                if (Math.abs(oldCentroids.get(i)[j] - newCentroids.get(i)[j]) > 0.0001) {
                    return false;
                }
            }
        }
        return true;
    }
}