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
public class QuestionDto {
    private Difficulty difficulty;
    private Topic topic;
    private String context;
    private Integer correctAnswer;
}
