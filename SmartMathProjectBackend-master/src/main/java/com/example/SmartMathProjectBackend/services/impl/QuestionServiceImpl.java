package com.example.SmartMathProjectBackend.services.impl;

import com.example.SmartMathProjectBackend.entities.*;
import com.example.SmartMathProjectBackend.entities.dtos.FeedbackDto;
import com.example.SmartMathProjectBackend.entities.dtos.QuestionDto;
import com.example.SmartMathProjectBackend.enums.Difficulty;
import com.example.SmartMathProjectBackend.enums.Topic;
import com.example.SmartMathProjectBackend.repositories.*;
import com.example.SmartMathProjectBackend.services.QuestionService;
import com.example.SmartMathProjectBackend.services.UserBehaviorService;
import com.example.SmartMathProjectBackend.utils.Constants;
import com.example.SmartMathProjectBackend.utils.ExpressionNode;
import com.example.SmartMathProjectBackend.utils.GeneralUtils;
import com.example.SmartMathProjectBackend.utils.LinearEquation;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

@Getter
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final UserProgressRepository userProgressRepository;
    private final UserRepository userRepository;
    private final UserHistoryRepository userHistoryRepository;
    private final UserBehaviorRepository userBehaviorRepository;
    private final AnomalyDetectionServiceImpl anomalyDetectionService;
    private final UserBehaviorService userBehaviorService;
    private final Random random = new Random();

    @Override
    public QuestionDto getQuestion(String token) {
        String questionText = null;
        Integer answer = null;
        Difficulty depth = null;
        Topic topic = null;
        Progress progress;

        User user = getUserByToken(token);
        if (user != null) {
            Optional<Progress> opt = userProgressRepository.findByUserId(user.getId());
            if (opt.isPresent()) {
                progress = opt.get();
                depth = progress.getCurrentDifficulty();
                topic = selectPersonalizedTopic(user, progress.getCurrentTopic());

                try {
                    if (Topic.EQ == topic) {
                        LinearEquation linearEquation = new LinearEquation(depth);
                        questionText = linearEquation.treeToString();
                        answer = linearEquation.solveForX();
                    } else {
                        ExpressionNode expr = new ExpressionNode(depth, topic);
                        questionText = expr.treeToString();
                        answer = expr.evaluate();
                    }
                    System.out.println("Equation: " + questionText);
                    System.out.println("ans: " + answer);
                } catch (Exception e) {
                    System.err.println("Error generating expression: " + e.getMessage());
                }

                Question question = new Question(depth, questionText, topic);
                questionRepository.save(question);

                progress.setCurrentQuestion(question);
                userProgressRepository.save(progress);

                LocalDateTime sendTime = LocalDateTime.now();
                UserHistory userHistory = new UserHistory(user, question, sendTime);
                userHistoryRepository.save(userHistory);
            }
        }

        return new QuestionDto(depth, topic, questionText, answer);
    }

    @Override
    public FeedbackDto submitAnswer(String token, int userAnswer) {
        Boolean isCorrect = null;
        Topic topic = null;
        Difficulty difficulty = null;
        Integer correctAnswers = null;
        Integer totalAnswers = null;
        boolean warning = false;

        User user = getUserByToken(token);
        if (user != null) {
            Progress progress = getUserProgress(user);
            if (progress != null) {
                UserHistory userHistory = getUserHistory(progress.getUser().getId(),
                        progress.getCurrentQuestion().getId());
                if (userHistory != null) {
                    if (anomalyDetectionService.detectCheatingBehavior(userHistory)) {
                        anomalyDetectionService.analyzeUserBehavior(user.getId());
                        warning = true;
                    }
                    ExpressionNode exp = new ExpressionNode(progress.getCurrentQuestion().getContext());

                    isCorrect = exp.evaluate() == userAnswer;
                    if (isCorrect) {
                        progress.setCorrectAnswers();
                        userHistory.setCorrect(true);
                        Boolean previousAnswer = wasPreviousAnswerCorrect(user.getId());
                        if (previousAnswer != null && previousAnswer) {
                            progress.setStreakCorrectAnswers();
                        }
                    } else {
                        progress.resetStreak();
                    }

                    progress.setTotalAnswers();
                    userHistory.setAnswerTime(LocalDateTime.now());

                    topic = progress.getCurrentTopic();
                    difficulty = progress.getCurrentDifficulty();
                    correctAnswers = progress.getCorrectAnswers();
                    totalAnswers = progress.getTotalAnswers();

                    double successRate = (double) correctAnswers / totalAnswers;

                    if (progress.getStreakCorrectAnswers() == Constants.STREAK) {
                        progress.levelUp();
                    } else if (totalAnswers >= Constants.MIN_QUESTIONS && totalAnswers < Constants.MAX_QUESTIONS) {
                        if (successRate >= Constants.SUCCESS_THRESHOLD) {
                            progress.levelUp();
                        }
                    } else if (progress.getTotalAnswers() == Constants.MAX_QUESTIONS) {
                        if (successRate >= Constants.SUCCESS_THRESHOLD) {
                            progress.levelUp();
                        } else {
                            progress.levelDown();
                        }
                    }

                    userProgressRepository.save(progress);
                    userHistoryRepository.save(userHistory);
                    userBehaviorService.updateUserBehavior(user);
                }
            }
        }

        return new FeedbackDto(isCorrect, topic, difficulty, Objects.requireNonNull(correctAnswers), totalAnswers, warning);
    }

    private Topic selectPersonalizedTopic(User user, Topic defaultTopic) {
        Optional<UserBehavior> behaviorOpt = userBehaviorRepository.findByUserId(user.getId());
        if (behaviorOpt.isEmpty()) {
            return Topic.ADD_SUB;
        }

        UserBehavior behavior = behaviorOpt.get();
        int clusterId = behavior.getClusterId();
        double successRateAddSub = behavior.getSuccessRateAddSub() != null ? behavior.getSuccessRateAddSub() : 0;
        double successRateMultDev = behavior.getSuccessRateMultDev() != null ? behavior.getSuccessRateMultDev() : 0;
        double proficiencyThreshold = Constants.SUCCESS_THRESHOLD;


        if (clusterId == 0) {
            if (successRateAddSub < proficiencyThreshold) {
                return Topic.ADD_SUB;
            } else if (successRateMultDev < proficiencyThreshold) {
                return Topic.MULT_DEV;
            } else {
                return Topic.EQ;
            }
        }


        if (clusterId == 1) {
            if (successRateAddSub < proficiencyThreshold) {
                return Topic.ADD_SUB;
            } else if (successRateMultDev < proficiencyThreshold) {
                return Topic.MULT_DEV;
            } else {
                return Topic.EQ;
            }
        }


        if (clusterId == 2) {
            if (successRateMultDev < proficiencyThreshold) {
                return Topic.MULT_DEV;
            } else {
                return Topic.EQ;
            }
        }

        
        return defaultTopic != null ? defaultTopic : Topic.ADD_SUB;
    }

    private Boolean wasPreviousAnswerCorrect(Long userId) {
        return GeneralUtils.getEntity(userHistoryRepository.getPreviousAnswerCorrectness(userId));
    }

    private User getUserByToken(String token) {
        return GeneralUtils.getEntity(userRepository.findByToken(token));
    }

    private Progress getUserProgress(User user) {
        return GeneralUtils.getEntity(userProgressRepository.findByUserId(user.getId()));
    }

    private UserHistory getUserHistory(Long userId, Long questionId) {
        return GeneralUtils.getEntity(userHistoryRepository.findByUserIdAndQuestionId(userId, questionId));
    }


}