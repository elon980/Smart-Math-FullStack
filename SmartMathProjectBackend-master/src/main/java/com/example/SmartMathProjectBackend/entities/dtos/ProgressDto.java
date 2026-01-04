package com.example.SmartMathProjectBackend.entities.dtos;

import com.example.SmartMathProjectBackend.enums.Difficulty;
import com.example.SmartMathProjectBackend.enums.Topic;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProgressDto {
    private Long userId;
    private String userName;
    private String fullName;
    private Long currentQuestionId;
    private Difficulty currentDifficulty;
    private Integer correctAnswers;
    private Integer totalAnswers;
    private Topic currentTopic;
    private Integer score;
    private Topic recommendedTopic;
    private Difficulty recommendedDifficulty;
    private Double confidenceScore;
    private Integer overallCorrectAnswers;
    private Integer overallTotalAnswers;
}
