package com.example.SmartMathProjectBackend.services.impl;

import com.example.SmartMathProjectBackend.entities.User;
import com.example.SmartMathProjectBackend.entities.UserHistory;
import com.example.SmartMathProjectBackend.repositories.UserHistoryRepository;
import com.example.SmartMathProjectBackend.services.AnomalyDetectionService;
import com.example.SmartMathProjectBackend.services.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.SmartMathProjectBackend.utils.Constants;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnomalyDetectionServiceImpl implements AnomalyDetectionService {

    private final UserHistoryRepository userHistoryRepository;
    private final EmailService emailService;



    @Override
    public boolean detectCheatingBehavior(UserHistory userHistory) {
        if (userHistory.getAnswerTime() == null || userHistory.getSendTime() == null) {
            return false;
        }


        long responseTime = Duration.between(userHistory.getSendTime(), userHistory.getAnswerTime()).getSeconds();


        if (responseTime < Constants.MIN_RESPONSE_TIME_SECONDS && userHistory.isCorrect()) {
            return true;
        }


        List<UserHistory> recentHistory = userHistoryRepository.findTop20ByUserIdOrderByAnswerTimeDesc(userHistory.getUser().getId());

        if (recentHistory.size() < 5) {
            return false;
        }


        long correctCount = recentHistory.stream().filter(UserHistory::isCorrect).count();
        double correctRatio = (double) correctCount / recentHistory.size();

        if (correctRatio >= Constants.PERFECT_SCORE_THRESHOLD) {

            double avgTime = recentHistory.stream()
                    .mapToLong(h -> Duration.between(h.getSendTime(), h.getAnswerTime()).getSeconds())
                    .average()
                    .orElse(0);

            double variance = recentHistory.stream()
                    .mapToDouble(h -> Math.pow(Duration.between(h.getSendTime(), h.getAnswerTime()).getSeconds() - avgTime, 2))
                    .average()
                    .orElse(0);

            double stdDev = Math.sqrt(variance);
            double coeffOfVariation = stdDev / avgTime;

            if (coeffOfVariation < Constants.TIME_VARIATION_THRESHOLD) {
                return true;
            }
        }


        int currentStreak = 0;
        for (UserHistory history : recentHistory) {
            if (history.isCorrect()) {
                currentStreak++;
                if (currentStreak >= Constants.CONSECUTIVE_CORRECT_THRESHOLD) {
                    return true;
                }
            } else {
                currentStreak = 0;
            }
        }

        return false;
    }

    @Override
    public void analyzeUserBehavior(Long userId) {
        List<UserHistory> recentHistory = userHistoryRepository.findTop20ByUserIdOrderByAnswerTimeDesc(userId);

        if (recentHistory.isEmpty()) {
            return;
        }

        User user = recentHistory.getFirst().getUser();
        int suspiciousCount = 0;

        for (UserHistory history : recentHistory) {
            if (detectCheatingBehavior(history)) {
                suspiciousCount++;
            }
        }


        if ((double) suspiciousCount / recentHistory.size() > Constants.THIRD) {
            sendAdminAlert(user, suspiciousCount, recentHistory.size());
        }
    }

    private void sendAdminAlert(User user, int suspiciousCount, int totalAnswers) {
        String subject = "Suspicious User Activity Detected";
        String message = String.format(
                "Potential cheating detected for user: %s %s (%s)\n" +
                        "Suspicious answers: %d out of %d\n" +
                        "Please review this user's activity.",
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                suspiciousCount,
                totalAnswers
        );

        emailService.sendSimpleMessage(user.getEmail(), subject, message);
    }
}
