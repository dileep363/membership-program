package com.firstclub.membership.subscription;

import com.firstclub.membership.exception.SubscriptionAlreadyActiveException;
import com.firstclub.membership.exception.PlanTierPricingNotFoundException;
import com.firstclub.membership.plan.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock private SubscriptionRepository subscriptionRepository;
    @Mock private PlanRepository planRepository;
    @Mock private TierRepository tierRepository;
    @Mock private PlanTierPricingRepository pricingRepository;
    @InjectMocks private SubscriptionService subscriptionService;

    @Test
    void subscribeShouldCreateActiveSubscription() {
        MembershipPlan plan = new MembershipPlan(1L, "Monthly", 30, true);
        MembershipTier tier = new MembershipTier(2L, "GOLD", 2, true);
        PlanTierPricing pricing = new PlanTierPricing(1L, plan, tier, new BigDecimal("199"), true);

        when(subscriptionRepository.findByUserIdAndStatus(42L, SubscriptionStatus.ACTIVE))
            .thenReturn(Optional.empty());
        when(planRepository.findById(1L)).thenReturn(Optional.of(plan));
        when(tierRepository.findById(2L)).thenReturn(Optional.of(tier));
        when(pricingRepository.findByPlanIdAndTierIdAndActiveTrue(1L, 2L))
            .thenReturn(Optional.of(pricing));
        when(subscriptionRepository.save(any())).thenAnswer(inv -> {
            Subscription s = inv.getArgument(0);
            s.setId(100L);
            return s;
        });

        Subscription result = subscriptionService.subscribe(42L, 1L, 2L);

        assertThat(result.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(result.getUserId()).isEqualTo(42L);
    }

    @Test
    void subscribeShouldThrowWhenAlreadyActive() {
        Subscription existing = new Subscription();
        existing.setStatus(SubscriptionStatus.ACTIVE);
        when(subscriptionRepository.findByUserIdAndStatus(42L, SubscriptionStatus.ACTIVE))
            .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> subscriptionService.subscribe(42L, 1L, 2L))
            .isInstanceOf(SubscriptionAlreadyActiveException.class);
    }

    @Test
    void subscribeShouldThrowWhenNoPricingExists() {
        MembershipPlan plan = new MembershipPlan(1L, "Monthly", 30, true);
        MembershipTier tier = new MembershipTier(2L, "GOLD", 2, true);

        when(subscriptionRepository.findByUserIdAndStatus(42L, SubscriptionStatus.ACTIVE))
            .thenReturn(Optional.empty());
        when(planRepository.findById(1L)).thenReturn(Optional.of(plan));
        when(tierRepository.findById(2L)).thenReturn(Optional.of(tier));
        when(pricingRepository.findByPlanIdAndTierIdAndActiveTrue(1L, 2L))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> subscriptionService.subscribe(42L, 1L, 2L))
            .isInstanceOf(PlanTierPricingNotFoundException.class);
    }
}
