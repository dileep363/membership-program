package com.firstclub.membership.config;

import com.firstclub.membership.benefit.BenefitService;
import com.firstclub.membership.benefit.BenefitType;
import com.firstclub.membership.plan.*;
import com.firstclub.membership.tier.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@Profile("local")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PlanService planService;
    private final BenefitService benefitService;
    private final TierCriteriaConfigRepository criteriaConfigRepository;

    @Override
    public void run(String... args) {
        if (!planService.getActivePlans().isEmpty()) {
            log.info("Seed data already present, skipping.");
            return;
        }

        MembershipPlan monthly = planService.createPlan("Monthly", 30);
        MembershipPlan quarterly = planService.createPlan("Quarterly", 90);
        MembershipPlan yearly = planService.createPlan("Yearly", 365);

        MembershipTier silver = planService.createTier("SILVER", 1);
        MembershipTier gold = planService.createTier("GOLD", 2);
        MembershipTier platinum = planService.createTier("PLATINUM", 3);

        planService.setPricing(monthly.getId(), silver.getId(), new BigDecimal("99"));
        planService.setPricing(monthly.getId(), gold.getId(), new BigDecimal("199"));
        planService.setPricing(monthly.getId(), platinum.getId(), new BigDecimal("399"));
        planService.setPricing(quarterly.getId(), silver.getId(), new BigDecimal("249"));
        planService.setPricing(quarterly.getId(), gold.getId(), new BigDecimal("499"));
        planService.setPricing(quarterly.getId(), platinum.getId(), new BigDecimal("999"));
        planService.setPricing(yearly.getId(), silver.getId(), new BigDecimal("799"));
        planService.setPricing(yearly.getId(), gold.getId(), new BigDecimal("1599"));
        planService.setPricing(yearly.getId(), platinum.getId(), new BigDecimal("2999"));

        TierCriteriaConfig goldCount = new TierCriteriaConfig();
        goldCount.setTier(gold);
        goldCount.setCriteriaType(CriteriaType.ORDER_COUNT);
        goldCount.setOperator(CriteriaOperator.OR);
        goldCount.setThresholdValue(new BigDecimal("5"));
        goldCount.setWindowDays(30);
        criteriaConfigRepository.save(goldCount);

        TierCriteriaConfig goldValue = new TierCriteriaConfig();
        goldValue.setTier(gold);
        goldValue.setCriteriaType(CriteriaType.ORDER_VALUE);
        goldValue.setOperator(CriteriaOperator.OR);
        goldValue.setThresholdValue(new BigDecimal("2000"));
        goldValue.setWindowDays(30);
        criteriaConfigRepository.save(goldValue);

        TierCriteriaConfig platCount = new TierCriteriaConfig();
        platCount.setTier(platinum);
        platCount.setCriteriaType(CriteriaType.ORDER_COUNT);
        platCount.setOperator(CriteriaOperator.AND);
        platCount.setThresholdValue(new BigDecimal("20"));
        platCount.setWindowDays(30);
        criteriaConfigRepository.save(platCount);

        TierCriteriaConfig platValue = new TierCriteriaConfig();
        platValue.setTier(platinum);
        platValue.setCriteriaType(CriteriaType.ORDER_VALUE);
        platValue.setOperator(CriteriaOperator.AND);
        platValue.setThresholdValue(new BigDecimal("10000"));
        platValue.setWindowDays(30);
        criteriaConfigRepository.save(platValue);

        benefitService.addBenefit(silver, BenefitType.FREE_DELIVERY, null);
        benefitService.addBenefit(gold, BenefitType.FREE_DELIVERY, null);
        benefitService.addBenefit(gold, BenefitType.EXTRA_DISCOUNT, new BigDecimal("10"));
        benefitService.addBenefit(platinum, BenefitType.FREE_DELIVERY, null);
        benefitService.addBenefit(platinum, BenefitType.EXTRA_DISCOUNT, new BigDecimal("15"));
        benefitService.addBenefit(platinum, BenefitType.PRIORITY_SUPPORT, null);

        log.info("Seed data loaded: 3 plans, 3 tiers, 9 pricing rows, 2 criteria sets, 6 benefits");
    }
}
