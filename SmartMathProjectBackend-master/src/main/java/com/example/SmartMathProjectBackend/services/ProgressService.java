package com.example.SmartMathProjectBackend.services;

import com.example.SmartMathProjectBackend.entities.dtos.ProgressDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProgressService {

     ProgressDto getProgress(Long userId);
     void updateProgress(ProgressDto progress);
     List<ProgressDto>  getAllUsersProgress();
}
