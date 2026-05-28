package com.firstclub.membership.plan;

import com.firstclub.membership.benefit.TierBenefitConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
@AllArgsConstructor
public class PlansOverview {
    private List<MembershipPlan> plans;
    private List<MembershipTier> tiers;
    private Map<Long, List<PlanTierPricing>> pricingByPlan;
    private Map<Long, List<TierBenefitConfig>> benefitsByTier;
}
