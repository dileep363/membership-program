package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;
import org.springframework.stereotype.Component;

@Component
public class CohortCriteria implements TierCriteria {
    @Override
    public boolean evaluate(UserOrderSummary summary, TierCriteriaConfig config) {
        return config.getCohortId() != null && config.getCohortId().equals(summary.getCohortId());
    }
}
