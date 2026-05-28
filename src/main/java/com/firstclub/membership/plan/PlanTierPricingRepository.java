package com.firstclub.membership.plan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PlanTierPricingRepository extends JpaRepository<PlanTierPricing, Long> {
    List<PlanTierPricing> findByPlanIdAndActiveTrue(Long planId);
    Optional<PlanTierPricing> findByPlanIdAndTierIdAndActiveTrue(Long planId, Long tierId);
}
