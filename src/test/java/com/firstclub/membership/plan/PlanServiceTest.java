package com.firstclub.membership.plan;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanServiceTest {

    @Mock private PlanRepository planRepository;
    @Mock private TierRepository tierRepository;
    @Mock private PlanTierPricingRepository pricingRepository;
    @InjectMocks private PlanService planService;

    @Test
    void getActivePlansShouldReturnAllActivePlans() {
        MembershipPlan monthly = new MembershipPlan(1L, "Monthly", 30, true);
        when(planRepository.findByActiveTrue()).thenReturn(List.of(monthly));

        List<MembershipPlan> plans = planService.getActivePlans();

        assertThat(plans).hasSize(1);
        assertThat(plans.get(0).getName()).isEqualTo("Monthly");
    }

    @Test
    void getTiersForPlanShouldReturnPricingRows() {
        MembershipTier gold = new MembershipTier(2L, "GOLD", 2, true);
        MembershipPlan monthly = new MembershipPlan(1L, "Monthly", 30, true);
        PlanTierPricing pricing = new PlanTierPricing(1L, monthly, gold, new BigDecimal("199"), true);

        when(pricingRepository.findByPlanIdAndActiveTrue(1L)).thenReturn(List.of(pricing));

        List<PlanTierPricing> result = planService.getTiersForPlan(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPrice()).isEqualByComparingTo("199");
    }
}
