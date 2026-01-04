package com.example.SmartMathProjectBackend.entities.dtos;

import lombok.Getter;

import java.util.Map;

@Getter
public class ChartDto {
    private final Map<String, Integer> clusterDistribution;
    private final Map<String, Integer> topicDistribution;
    private final Map<String, Double> successRates;

    public ChartDto(Map<String, Integer> clusterDistribution,
                        Map<String, Integer> topicDistribution,
                        Map<String, Double> successRates) {
        this.clusterDistribution = clusterDistribution;
        this.topicDistribution = topicDistribution;
        this.successRates = successRates;
    }
}