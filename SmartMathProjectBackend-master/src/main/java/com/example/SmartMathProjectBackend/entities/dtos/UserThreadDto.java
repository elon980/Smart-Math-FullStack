package com.example.SmartMathProjectBackend.entities.dtos;

import com.example.SmartMathProjectBackend.enums.Difficulty;
import com.example.SmartMathProjectBackend.enums.Topic;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserThreadDto {
    private String username;
    private String questionContext;
    private Topic topic;
    private Difficulty difficulty;
    private Boolean isCorrect;
    private LocalDateTime sendTime;
    private LocalDateTime answerTime;
}