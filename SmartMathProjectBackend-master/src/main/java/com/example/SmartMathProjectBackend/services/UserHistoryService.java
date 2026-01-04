package com.example.SmartMathProjectBackend.services;

import com.example.SmartMathProjectBackend.entities.dtos.TopicStatsDto;
import com.example.SmartMathProjectBackend.entities.dtos.UserThreadDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserHistoryService {
    List<TopicStatsDto> getUserTopicStatsByToken(String token);
    List<UserThreadDto> getAllUserThreads(String adminToken);
    List<TopicStatsDto> getAllUsersTopicStats();


}
