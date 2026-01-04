package com.example.SmartMathProjectBackend.services.impl;

import com.example.SmartMathProjectBackend.entities.Progress;
import com.example.SmartMathProjectBackend.entities.Question;
import com.example.SmartMathProjectBackend.entities.User;
import com.example.SmartMathProjectBackend.entities.dtos.ProgressDto;
import com.example.SmartMathProjectBackend.repositories.ProgressRepository;
import com.example.SmartMathProjectBackend.repositories.QuestionRepository;
import com.example.SmartMathProjectBackend.repositories.UserProgressRepository;
import com.example.SmartMathProjectBackend.repositories.UserRepository;
import com.example.SmartMathProjectBackend.services.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {

    private final UserProgressRepository userProgressRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final ProgressRepository  progressRepository;

    @Override
    public ProgressDto getProgress(Long userId) {
        Progress progress = progressRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Progress not found for user id: " + userId));

        return convertToDto(progress);
    }


    @Override
    public void updateProgress(ProgressDto progressDto) {
        Progress progress = convertToEntity(progressDto);
        userProgressRepository.save(progress);
    }

    private ProgressDto convertToDto(Progress progress) {
        ProgressDto dto = new ProgressDto();
        dto.setUserId(progress.getUser().getId());
        dto.setFullName(progress.getUser().getFirstName() + " " + progress.getUser().getLastName());
        dto.setCurrentQuestionId(progress.getCurrentQuestion().getId());
        dto.setCurrentDifficulty(progress.getCurrentDifficulty());
        dto.setCurrentTopic(progress.getCurrentTopic());
        dto.setScore(progress.getCorrectAnswers());
        return dto;
    }

    private Progress convertToEntity(ProgressDto dto) {
        Progress progress = new Progress();
        User user = userRepository.findById(dto.getUserId()).orElseThrow(() -> new RuntimeException("User not found"));
        progress.setUser(user);
        Question question = questionRepository.findById(dto.getCurrentQuestionId()).orElseThrow(() -> new RuntimeException("Question not found"));
        progress.setCurrentQuestion(question);
        progress.setCurrentDifficulty(dto.getCurrentDifficulty());
        progress.setCurrentTopic(dto.getCurrentTopic());
        progress.setCorrectAnswers(dto.getScore());

        return progress;
    }

    public List<ProgressDto> getAllUsersProgress() {
        List<Progress> allProgress = progressRepository.findAll();

        return allProgress.stream()
                .map(progress -> {
                    ProgressDto dto = new ProgressDto();
                    dto.setUserId(progress.getUser().getId());
                    dto.setUserName(progress.getUser().getEmail());
                    dto.setFullName(progress.getUser().getFirstName() + " "+ progress.getUser().getLastName());
                    dto.setCurrentDifficulty(progress.getCurrentDifficulty());
                    dto.setCurrentTopic(progress.getCurrentTopic());
                    dto.setCorrectAnswers(progress.getCorrectAnswers());
                    dto.setTotalAnswers(progress.getTotalAnswers());

                    return dto;
                })
                .collect(Collectors.toList());
    }
}