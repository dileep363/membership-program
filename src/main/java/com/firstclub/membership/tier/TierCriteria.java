package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;

public interface TierCriteria {
    boolean evaluate(UserOrderSummary summary, TierCriteriaConfig config);
}
