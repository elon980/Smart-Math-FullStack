package com.example.SmartMathProjectBackend.entities.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TopicStatsDto {
    private String topicName;
    private Long totalCorrect;
    private Long totalAsked;
    private Duration bestTime;
    private Duration averageTime;
}