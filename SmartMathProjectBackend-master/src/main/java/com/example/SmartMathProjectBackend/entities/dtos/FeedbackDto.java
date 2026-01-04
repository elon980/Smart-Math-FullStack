package com.example.SmartMathProjectBackend.entities.dtos;

import com.example.SmartMathProjectBackend.enums.Difficulty;
import com.example.SmartMathProjectBackend.enums.Topic;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FeedbackDto {
    private Boolean correct;
    private Topic currentTopic;
    private Difficulty currentDifficulty;
    private int correctAnswers;
    private int totalAnswers;
    private boolean warning;
}