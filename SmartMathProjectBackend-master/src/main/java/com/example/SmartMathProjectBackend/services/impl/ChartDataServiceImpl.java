package com.example.SmartMathProjectBackend.services.impl;

import com.example.SmartMathProjectBackend.entities.Progress;
import com.example.SmartMathProjectBackend.entities.UserBehavior;
import com.example.SmartMathProjectBackend.entities.dtos.ChartDto;
import com.example.SmartMathProjectBackend.enums.Topic;
import com.example.SmartMathProjectBackend.repositories.UserBehaviorRepository;
import com.example.SmartMathProjectBackend.repositories.UserProgressRepository;
import com.example.SmartMathProjectBackend.services.ChartDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChartDataServiceImpl implements ChartDataService {

    private final UserBehaviorRepository userBehaviorRepository;
    private final UserProgressRepository userProgressRepository;

    public ChartDto getChartData() {
        List<UserBehavior> behaviors = userBehaviorRepository.findAll();
        List<Progress> progresses = userProgressRepository.findAll();


        Map<String, Integer> clusterCounts = getStringIntegerMap(behaviors);


        Map<String, Integer> topicCounts = getIntegerMap(progresses);


        Map<String, Double> successRates = getStringDoubleMap(behaviors);

        return new ChartDto(clusterCounts, topicCounts, successRates);
    }

    private static Map<String, Integer> getIntegerMap(List<Progress> progresses) {
        Map<String, Integer> topicCounts = new HashMap<>();
        topicCounts.put("Addition/Subtraction", 0);
        topicCounts.put("Multiplication/Division", 0);
        topicCounts.put("Equations", 0);
        for (Progress progress : progresses) {
            Topic topic = progress.getCurrentTopic();
            String key = topic == Topic.ADD_SUB ? "Addition/Subtraction" :
                    topic == Topic.MULT_DEV ? "Multiplication/Division" : "Equations";
            topicCounts.put(key, topicCounts.get(key) + 1);
        }
        return topicCounts;
    }

    private static Map<String, Integer> getStringIntegerMap(List<UserBehavior> behaviors) {
        Map<String, Integer> clusterCounts = new HashMap<>();
        clusterCounts.put("Beginner (Cluster 0)", 0);
        clusterCounts.put("Intermediate (Cluster 1)", 0);
        clusterCounts.put("Advanced (Cluster 2)", 0);
        for (UserBehavior behavior : behaviors) {
            int clusterId = behavior.getClusterId();
            String key = clusterId == 0 ? "Beginner (Cluster 0)" :
                    clusterId == 1 ? "Intermediate (Cluster 1)" : "Advanced (Cluster 2)";
            clusterCounts.put(key, clusterCounts.get(key) + 1);
        }
        return clusterCounts;
    }

    public Map<String, Double> getStringDoubleMap(List<UserBehavior> behaviors) {
        Map<String, Double> successRates = new HashMap<>();
        double addSubTotal = 0, multDivTotal = 0, eqTotal = 0;
        int addSubCount = 0, multDivCount = 0, eqCount = 0;
        for (UserBehavior behavior : behaviors) {
            if (behavior.getSuccessRateAddSub() != null) {
                addSubTotal += behavior.getSuccessRateAddSub();
                addSubCount++;
            }
            if (behavior.getSuccessRateMultDev() != null) {
                multDivTotal += behavior.getSuccessRateMultDev();
                multDivCount++;
            }
            if (behavior.getSuccessRateEq() != null) {
                eqTotal += behavior.getSuccessRateEq();
                eqCount++;
            }
        }
        successRates.put("Addition/Subtraction", addSubCount > 0 ? addSubTotal / addSubCount : 0);
        successRates.put("Multiplication/Division", multDivCount > 0 ? multDivTotal / multDivCount : 0);
        successRates.put("Equations", eqCount > 0 ? eqTotal / eqCount : 0);
        return successRates;
    }
}