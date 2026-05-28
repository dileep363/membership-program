package com.firstclub.membership.tier;

import com.firstclub.membership.plan.MembershipTier;
import com.firstclub.membership.subscription.Subscription;
import com.firstclub.membership.subscription.SubscriptionRepository;
import com.firstclub.membership.subscription.SubscriptionService;
import com.firstclub.membership.subscription.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TierReconciliationJob {

    private final SubscriptionRepository subscriptionRepository;
    private final TierEvaluationEngine evaluationEngine;
    private final SubscriptionService subscriptionService;

    @Async("tierReconciliationExecutor")
    @Scheduled(cron = "0 0 2 * * *")
    public void run() {
        log.info("Starting tier reconciliation job");
        int page = 0;
        int pageSize = 100;
        int totalUpdated = 0;

        Page<Subscription> subs;
        do {
            subs = subscriptionRepository.findByStatus(
                SubscriptionStatus.ACTIVE, PageRequest.of(page, pageSize));

            for (Subscription sub : subs.getContent()) {
                try {
                    MembershipTier recommended = evaluationEngine.evaluate(sub.getUserId());
                    if (!recommended.getId().equals(sub.getTier().getId())) {
                        subscriptionService.updateTier(sub.getId(), recommended);
                        totalUpdated++;
                        log.info("Reconciliation: user {} tier {} -> {}",
                            sub.getUserId(), sub.getTier().getName(), recommended.getName());
                    }
                } catch (Exception e) {
                    log.error("Reconciliation failed for subscription {}: {}", sub.getId(), e.getMessage());
                }
            }
            page++;
        } while (subs.hasNext());

        log.info("Tier reconciliation complete. Updated: {}", totalUpdated);
    }
}
