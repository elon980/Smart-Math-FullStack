package com.example.SmartMathProjectBackend.mappers;

import com.example.SmartMathProjectBackend.entities.dtos.TopicStatsDto;
import com.example.SmartMathProjectBackend.enums.Topic;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class TopicStatsMapper {

    public TopicStatsDto mapToTopicStatsDto(Object[] row) {
        Long topicCode = ((Number) row[0]).longValue();
        Long totalAsked = ((Number) row[1]).longValue();
        Long totalCorrect = ((Number) row[2]).longValue();

        Double bestTimeSeconds = row[3] != null ? ((Number) row[3]).doubleValue() : null;
        Double avgTimeSeconds = row[4] != null ? ((Number) row[4]).doubleValue() : null;

        Topic topic = Topic.fromCode(topicCode);
        String topicName = topic != null ? topic.name() : "Unknown";

        return new TopicStatsDto(
                topicName,
                totalCorrect,
                totalAsked,
                bestTimeSeconds != null ? Duration.ofSeconds(bestTimeSeconds.longValue()) : null,
                avgTimeSeconds != null ? Duration.ofSeconds(avgTimeSeconds.longValue()) : null
        );
    }
}