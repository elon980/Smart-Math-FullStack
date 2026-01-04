package com.example.SmartMathProjectBackend.controllers;

import com.example.SmartMathProjectBackend.entities.dtos.ProgressDto;
import com.example.SmartMathProjectBackend.services.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin("*")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/progress")
public class ProgressController {

    private final ProgressService progressService;

    @GetMapping("/get/{userId}")
    public ResponseEntity<?> getProgress(@PathVariable Long userId) {
        try {
            ProgressDto progress = progressService.getProgress(userId);
            return ResponseEntity.ok(progress);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/get/all")
    public List<ProgressDto> getAllProgress() {
        return progressService.getAllUsersProgress();
    }

    @PostMapping("/update")
    public void updateProgress(@RequestBody ProgressDto progressDto) {
        progressService.updateProgress(progressDto);
    }
}
