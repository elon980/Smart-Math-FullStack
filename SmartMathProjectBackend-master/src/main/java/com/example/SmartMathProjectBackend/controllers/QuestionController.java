package com.example.SmartMathProjectBackend.controllers;

import com.example.SmartMathProjectBackend.entities.dtos.FeedbackDto;
import com.example.SmartMathProjectBackend.entities.dtos.QuestionDto;
import com.example.SmartMathProjectBackend.services.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/question")
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping("/generate")
    public QuestionDto generateQuestion(@RequestParam String token) {
        System.out.println(token);
        return questionService.getQuestion(token);
    }

    @PostMapping("/submit")
    public FeedbackDto submitAnswer(@RequestParam String token,
                                    @RequestParam int userAnswer) {
        return questionService.submitAnswer(token, userAnswer);
    }


}