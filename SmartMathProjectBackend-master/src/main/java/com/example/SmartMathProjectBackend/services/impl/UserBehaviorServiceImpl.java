package com.example.SmartMathProjectBackend.services.impl;

import com.example.SmartMathProjectBackend.entities.User;
import com.example.SmartMathProjectBackend.entities.UserBehavior;
import com.example.SmartMathProjectBackend.entities.UserHistory;
import com.example.SmartMathProjectBackend.repositories.UserBehaviorRepository;
import com.example.SmartMathProjectBackend.repositories.UserHistoryRepository;
import com.example.SmartMathProjectBackend.services.UserBehaviorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserBehaviorServiceImpl implements UserBehaviorService {

    private final UserBehaviorRepository userBehaviorRepository;
    private final UserHistoryRepository userHistoryRepository;

    @Override
    public void updateUserBehavior(User user) {
        UserBehavior behavior = userBehaviorRepository.findByUserId(user.getId())
                .orElse(new UserBehavior(user, 0.0, 0.0, 0.0, 0.0, 0.0,0.0,0.0,0,0.0,0));

        List<UserHistory> histories = userHistoryRepository.findByUserId(user.getId());
        if (histories.isEmpty()) return;


        double totalResponseTime = 0;
        int responseCount = 0;
        for (UserHistory history : histories) {
            if (history.getSendTime() != null && history.getAnswerTime() != null) {
                totalResponseTime += Duration.between(history.getSendTime(), history.getAnswerTime()).toSeconds();
                responseCount++;
            }
        }
        behavior.setAvgResponseTime(responseCount > 0 ? totalResponseTime / responseCount : 0);


        int addCorrect = 0, addTotal = 0;
        int subCorrect = 0, subTotal = 0;
        int multCorrect = 0, multTotal = 0;
        int divCorrect = 0, divTotal = 0;


        for (UserHistory history : histories) {
            String question = history.getQuestion().getContext();
            if (question.contains("+")) {
                if (history.isCorrect()) addCorrect++;
                addTotal++;
            } else if (question.contains("-")) {
                if (history.isCorrect()) subCorrect++;
                subTotal++;
            } else if (question.contains("*")) {
                if (history.isCorrect()) multCorrect++;
                multTotal++;
            } else if (question.contains("/")) {
                if (history.isCorrect()) divCorrect++;
                divTotal++;
            }
        }

        behavior.setSuccessRateAddition(addTotal > 0 ? (double) addCorrect / addTotal : null);
        behavior.setSuccessRateSubtraction(subTotal > 0 ? (double) subCorrect / subTotal : null);
        behavior.setSuccessRateMultiplication(multTotal > 0 ? (double) multCorrect / multTotal : null);
        behavior.setSuccessRateDivision(divTotal > 0 ? (double) divCorrect / divTotal : null);
        behavior.setAvgStreak(histories.stream().mapToInt(h -> h.isCorrect() ? 1 : 0).sum() / histories.size());
        behavior.setSuccessRateAddSub(addTotal > 0 ? (double) (addCorrect + subCorrect) / (addTotal + subTotal) : null);
        behavior.setSuccessRateMultDev(multTotal > 0 ? (double) (multCorrect + divCorrect) / (multTotal + divTotal) : null);

        userBehaviorRepository.save(behavior);
    }
}