package com.firstclub.membership.subscription;

import com.firstclub.membership.exception.*;
import com.firstclub.membership.plan.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final TierRepository tierRepository;
    private final PlanTierPricingRepository pricingRepository;

    @Transactional
    public Subscription subscribe(Long userId, Long planId, Long tierId) {
        subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
            .ifPresent(s -> { throw new SubscriptionAlreadyActiveException(userId); });

        MembershipPlan plan = planRepository.findById(planId)
            .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + planId));
        MembershipTier tier = tierRepository.findById(tierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + tierId));

        var pricing = pricingRepository.findByPlanIdAndTierIdAndActiveTrue(planId, tierId)
            .orElseThrow(() -> new PlanTierPricingNotFoundException(planId, tierId));

        Subscription sub = new Subscription();
        sub.setUserId(userId);
        sub.setPlan(plan);
        sub.setTier(tier);
        sub.setLockedPrice(pricing.getPrice());
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setStartDate(LocalDateTime.now());
        sub.setEndDate(LocalDateTime.now().plusDays(plan.getDurationDays()));

        return subscriptionRepository.save(sub);
    }

    @Transactional
    public Subscription updateTier(Long subscriptionId, MembershipTier newTier) {
        int maxRetries = 2;
        for (int attempt = 0; attempt < maxRetries; attempt++) {
            try {
                Subscription sub = subscriptionRepository.findById(subscriptionId)
                    .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
                if (sub.getTier().getId().equals(newTier.getId())) {
                    return sub;
                }
                log.info("Tier change for subscription {}: {} -> {}", subscriptionId,
                    sub.getTier().getName(), newTier.getName());
                sub.setTier(newTier);
                return subscriptionRepository.save(sub);
            } catch (ObjectOptimisticLockingFailureException e) {
                if (attempt == maxRetries - 1) throw e;
                log.warn("Optimistic lock conflict on subscription {}, retrying...", subscriptionId);
            }
        }
        throw new IllegalStateException("Failed to update tier after retries");
    }

    @Transactional
    public Subscription upgradeTier(Long subscriptionId, Long newTierId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
            .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
        MembershipTier newTier = tierRepository.findById(newTierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + newTierId));

        if (newTier.getLevel() <= sub.getTier().getLevel()) {
            throw new InvalidTierTransitionException(
                "Upgrade requires higher tier level. Current: " + sub.getTier().getName());
        }
        return updateTier(subscriptionId, newTier);
    }

    @Transactional
    public Subscription downgradeTier(Long subscriptionId, Long newTierId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
            .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
        MembershipTier newTier = tierRepository.findById(newTierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + newTierId));

        if (newTier.getLevel() >= sub.getTier().getLevel()) {
            throw new InvalidTierTransitionException(
                "Downgrade requires lower tier level. Current: " + sub.getTier().getName());
        }
        return updateTier(subscriptionId, newTier);
    }

    @Transactional
    public Subscription cancel(Long subscriptionId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
            .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
        sub.setStatus(SubscriptionStatus.CANCELLED);
        return subscriptionRepository.save(sub);
    }

    public Subscription getActiveSubscription(Long userId) {
        return subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
            .orElseThrow(() -> new SubscriptionNotFoundException(userId));
    }
}
