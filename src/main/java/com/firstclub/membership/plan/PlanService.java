package com.firstclub.membership.plan;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;
    private final TierRepository tierRepository;
    private final PlanTierPricingRepository pricingRepository;

    public List<MembershipPlan> getActivePlans() {
        return planRepository.findByActiveTrue();
    }

    public List<PlanTierPricing> getTiersForPlan(Long planId) {
        return pricingRepository.findByPlanIdAndActiveTrue(planId);
    }

    public Optional<PlanTierPricing> getPricing(Long planId, Long tierId) {
        return pricingRepository.findByPlanIdAndTierIdAndActiveTrue(planId, tierId);
    }

    public List<MembershipTier> getActiveTiers() {
        return tierRepository.findByActiveTrueOrderByLevelAsc();
    }

    @Transactional
    public MembershipPlan createPlan(String name, int durationDays) {
        MembershipPlan plan = new MembershipPlan();
        plan.setName(name);
        plan.setDurationDays(durationDays);
        plan.setActive(true);
        return planRepository.save(plan);
    }

    @Transactional
    public MembershipTier createTier(String name, int level) {
        MembershipTier tier = new MembershipTier();
        tier.setName(name);
        tier.setLevel(level);
        tier.setActive(true);
        return tierRepository.save(tier);
    }

    @Transactional
    public PlanTierPricing setPricing(Long planId, Long tierId, BigDecimal price) {
        MembershipPlan plan = planRepository.findById(planId)
            .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + planId));
        MembershipTier tier = tierRepository.findById(tierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + tierId));

        PlanTierPricing pricing = pricingRepository.findByPlanIdAndTierIdAndActiveTrue(planId, tierId)
            .orElse(new PlanTierPricing());
        pricing.setPlan(plan);
        pricing.setTier(tier);
        pricing.setPrice(price);
        pricing.setActive(true);
        return pricingRepository.save(pricing);
    }
}
