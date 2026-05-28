package com.firstclub.membership.order;

import com.firstclub.membership.plan.MembershipTier;
import com.firstclub.membership.subscription.Subscription;
import com.firstclub.membership.subscription.SubscriptionService;
import com.firstclub.membership.subscription.SubscriptionStatus;
import com.firstclub.membership.subscription.SubscriptionRepository;
import com.firstclub.membership.tier.TierEvaluationEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class TierEvaluationListener {

    private final TierEvaluationEngine evaluationEngine;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionService subscriptionService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderProcessed(OrderProcessedEvent event) {
        Long userId = event.userId();
        try {
            Optional<Subscription> subOpt = subscriptionRepository
                .findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE);
            if (subOpt.isEmpty()) return;

            MembershipTier recommended = evaluationEngine.evaluate(userId);
            Subscription sub = subOpt.get();

            if (!recommended.getId().equals(sub.getTier().getId())) {
                log.info("Auto tier change for user {}: {} -> {}", userId,
                    sub.getTier().getName(), recommended.getName());
                subscriptionService.updateTier(sub.getId(), recommended);
            }
        } catch (Exception e) {
            log.error("Tier evaluation failed for user {}: {}", userId, e.getMessage());
        }
    }
}
