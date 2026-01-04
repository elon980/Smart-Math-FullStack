package com.example.SmartMathProjectBackend.services;

import com.example.SmartMathProjectBackend.entities.UserBehavior;
import com.example.SmartMathProjectBackend.entities.dtos.ChartDto;

import java.util.List;
import java.util.Map;

public interface ChartDataService {
    ChartDto getChartData();
    Map<String, Double> getStringDoubleMap(List<UserBehavior> behaviors);

}
