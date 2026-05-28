package com.firstclub.membership.api;

import com.firstclub.membership.benefit.BenefitService;
import com.firstclub.membership.benefit.TierBenefitConfig;
import com.firstclub.membership.plan.*;
import com.firstclub.membership.plan.PlansOverview;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;
    private final BenefitService benefitService;

    @GetMapping("/plans/overview")
    public ResponseEntity<PlansOverview> getOverview() {
        return ResponseEntity.ok(planService.getOverview());
    }

    @GetMapping("/plans")
    public ResponseEntity<List<MembershipPlan>> getPlans() {
        return ResponseEntity.ok(planService.getActivePlans());
    }

    @GetMapping("/plans/{planId}/tiers")
    public ResponseEntity<List<PlanTierPricing>> getTiersForPlan(@PathVariable Long planId) {
        return ResponseEntity.ok(planService.getTiersForPlan(planId));
    }

    @GetMapping("/tiers")
    public ResponseEntity<List<MembershipTier>> getTiers() {
        return ResponseEntity.ok(planService.getActiveTiers());
    }

    @GetMapping("/tiers/{tierId}/benefits")
    public ResponseEntity<List<TierBenefitConfig>> getBenefits(@PathVariable Long tierId) {
        return ResponseEntity.ok(benefitService.getBenefitsForTier(tierId));
    }
}
