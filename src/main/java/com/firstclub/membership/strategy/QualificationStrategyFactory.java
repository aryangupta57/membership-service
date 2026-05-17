package com.firstclub.membership.strategy;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class QualificationStrategyFactory {

    private final List<QualificationStrategy> strategies;
    private Map<String, QualificationStrategy> strategyMap;

    @PostConstruct
    public void init() {
        strategyMap = new HashMap<>();
        for (QualificationStrategy strategy : strategies) {
            strategyMap.put(strategy.getRuleTypeCode(), strategy);
            log.info("Registered strategy: {} -> {}", strategy.getRuleTypeCode(), strategy.getClass().getSimpleName());
        }
    }

    public QualificationStrategy getStrategy(String ruleTypeCode) {
        QualificationStrategy strategy = strategyMap.get(ruleTypeCode);
        if (strategy == null) {
            throw new IllegalArgumentException("No strategy found for: " + ruleTypeCode);
        }
        return strategy;
    }
}
