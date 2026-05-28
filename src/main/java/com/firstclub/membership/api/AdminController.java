package com.firstclub.membership.api;

import com.firstclub.membership.benefit.BenefitService;
import com.firstclub.membership.benefit.BenefitType;
import com.firstclub.membership.benefit.TierBenefitConfig;
import com.firstclub.membership.plan.*;
import com.firstclub.membership.tier.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PlanService planService;
    private final BenefitService benefitService;
    private final TierCriteriaConfigRepository criteriaConfigRepository;
    private final TierRepository tierRepository;

    @PostMapping("/plans")
    public ResponseEntity<MembershipPlan> createPlan(@RequestBody Map<String, Object> body) {
        MembershipPlan plan = planService.createPlan(
            body.get("name").toString(),
            Integer.parseInt(body.get("durationDays").toString()));
        return ResponseEntity.status(HttpStatus.CREATED).body(plan);
    }

    @PostMapping("/tiers")
    public ResponseEntity<MembershipTier> createTier(@RequestBody Map<String, Object> body) {
        MembershipTier tier = planService.createTier(
            body.get("name").toString(),
            Integer.parseInt(body.get("level").toString()));
        return ResponseEntity.status(HttpStatus.CREATED).body(tier);
    }

    @PutMapping("/pricing/{planId}/{tierId}")
    public ResponseEntity<PlanTierPricing> setPricing(@PathVariable Long planId,
                                                        @PathVariable Long tierId,
                                                        @RequestBody Map<String, Object> body) {
        BigDecimal price = new BigDecimal(body.get("price").toString());
        return ResponseEntity.ok(planService.setPricing(planId, tierId, price));
    }

    @PostMapping("/tiers/{tierId}/criteria")
    public ResponseEntity<TierCriteriaConfig> addCriteria(@PathVariable Long tierId,
                                                           @RequestBody Map<String, Object> body) {
        MembershipTier tier = tierRepository.findById(tierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + tierId));

        TierCriteriaConfig config = new TierCriteriaConfig();
        config.setTier(tier);
        config.setCriteriaType(CriteriaType.valueOf(body.get("criteriaType").toString()));
        config.setOperator(CriteriaOperator.valueOf(body.get("operator").toString()));
        if (body.containsKey("thresholdValue")) {
            config.setThresholdValue(new BigDecimal(body.get("thresholdValue").toString()));
        }
        config.setWindowDays(body.containsKey("windowDays") ?
            Integer.parseInt(body.get("windowDays").toString()) : 30);
        if (body.containsKey("cohortId")) {
            config.setCohortId(body.get("cohortId").toString());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(criteriaConfigRepository.save(config));
    }

    @PostMapping("/tiers/{tierId}/benefits")
    public ResponseEntity<TierBenefitConfig> addBenefit(@PathVariable Long tierId,
                                                          @RequestBody Map<String, Object> body) {
        MembershipTier tier = tierRepository.findById(tierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + tierId));
        BenefitType benefitType = BenefitType.valueOf(body.get("benefitType").toString());
        BigDecimal value = body.containsKey("value") ?
            new BigDecimal(body.get("value").toString()) : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(
            benefitService.addBenefit(tier, benefitType, value));
    }
}
