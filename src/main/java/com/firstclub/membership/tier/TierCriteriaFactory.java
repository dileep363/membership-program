package com.firstclub.membership.tier;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class TierCriteriaFactory {

    private final Map<CriteriaType, TierCriteria> strategies;

    public TierCriteriaFactory(OrderCountCriteria orderCount,
                                OrderValueCriteria orderValue,
                                CohortCriteria cohort) {
        this.strategies = Map.of(
            CriteriaType.ORDER_COUNT, orderCount,
            CriteriaType.ORDER_VALUE, orderValue,
            CriteriaType.COHORT, cohort
        );
    }

    public TierCriteria getStrategy(CriteriaType type) {
        TierCriteria strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("No strategy for criteria type: " + type);
        }
        return strategy;
    }
}
