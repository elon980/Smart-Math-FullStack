package com.example.SmartMathProjectBackend.services.impl;

import com.example.SmartMathProjectBackend.entities.User;
import com.example.SmartMathProjectBackend.entities.UserHistory;
import com.example.SmartMathProjectBackend.entities.dtos.TopicStatsDto;
import com.example.SmartMathProjectBackend.entities.dtos.UserThreadDto;
import com.example.SmartMathProjectBackend.mappers.TopicStatsMapper;
import com.example.SmartMathProjectBackend.repositories.UserHistoryRepository;
import com.example.SmartMathProjectBackend.repositories.UserRepository;
import com.example.SmartMathProjectBackend.services.UserHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserHistoryServiceImpl implements UserHistoryService {

    private final UserHistoryRepository userHistoryRepository;
    private final TopicStatsMapper topicStatsMapper;
    private final UserRepository userRepository;


    public List<TopicStatsDto> getUserTopicStatsByToken(String token) {
        List<Object[]> rawStats = userHistoryRepository.getUserTopicStatsByToken(token);

        return rawStats.stream()
                .map(topicStatsMapper::mapToTopicStatsDto)
                .collect(Collectors.toList());
    }

    public List<TopicStatsDto> getAllUsersTopicStats() {
        List<Object[]> rawStats = userHistoryRepository.getAllUsersTopicStats();
        return rawStats.stream()
                .map(topicStatsMapper::mapToTopicStatsDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserThreadDto> getAllUserThreads(String adminToken) {
        User admin = userRepository.findByToken(adminToken)
                .orElseThrow(() -> new RuntimeException("Invalid admin token"));
        if (!admin.getIsAdmin()) {
            throw new RuntimeException("User is not an admin");
        }

        List<UserHistory> histories = userHistoryRepository.findAll();
        return histories.stream()
                .map(history -> {
                    UserThreadDto dto = new UserThreadDto();
                    dto.setUsername(history.getUser().getEmail());
                    dto.setQuestionContext(history.getQuestion().getContext());
                    dto.setTopic(history.getQuestion().getTopic());
                    dto.setDifficulty(history.getQuestion().getDifficulty());
                    dto.setIsCorrect(history.isCorrect());
                    dto.setSendTime(history.getSendTime());
                    dto.setAnswerTime(history.getAnswerTime());
                    return dto;
                })
                .collect(Collectors.toList());
    }

}
