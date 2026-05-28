package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;
import com.firstclub.membership.order.UserOrderSummaryRepository;
import com.firstclub.membership.plan.MembershipTier;
import com.firstclub.membership.plan.TierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TierEvaluationEngine {

    private final TierRepository tierRepository;
    private final TierCriteriaConfigRepository criteriaConfigRepository;
    private final UserOrderSummaryRepository orderSummaryRepository;
    private final TierCriteriaFactory criteriaFactory;

    @Transactional(readOnly = true)
    public MembershipTier evaluate(Long userId) {
        Optional<UserOrderSummary> summaryOpt = orderSummaryRepository.findByUserId(userId);

        List<MembershipTier> tiersHighToLow = tierRepository.findByActiveTrueOrderByLevelDesc();

        for (MembershipTier tier : tiersHighToLow) {
            List<TierCriteriaConfig> configs = criteriaConfigRepository.findByTierId(tier.getId());
            if (configs.isEmpty()) {
                continue;
            }
            if (summaryOpt.isEmpty()) {
                continue;
            }
            if (qualifies(summaryOpt.get(), configs)) {
                return tier;
            }
        }

        return tiersHighToLow.get(tiersHighToLow.size() - 1);
    }

    private boolean qualifies(UserOrderSummary summary, List<TierCriteriaConfig> configs) {
        CriteriaOperator operator = configs.get(0).getOperator();
        if (operator == CriteriaOperator.OR) {
            return configs.stream().anyMatch(c -> criteriaFactory.getStrategy(c.getCriteriaType()).evaluate(summary, c));
        } else {
            return configs.stream().allMatch(c -> criteriaFactory.getStrategy(c.getCriteriaType()).evaluate(summary, c));
        }
    }
}
