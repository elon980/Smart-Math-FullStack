package com.example.SmartMathProjectBackend.services;

import com.example.SmartMathProjectBackend.entities.dtos.FeedbackDto;
import com.example.SmartMathProjectBackend.entities.dtos.QuestionDto;

public interface QuestionService {
    QuestionDto getQuestion(String token);

    FeedbackDto submitAnswer(String token, int userAnswer);
}