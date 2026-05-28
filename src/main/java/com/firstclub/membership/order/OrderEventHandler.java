package com.firstclub.membership.order;

import com.firstclub.membership.benefit.BenefitService;
import com.firstclub.membership.benefit.BenefitType;
import com.firstclub.membership.benefit.TierBenefitConfig;
import com.firstclub.membership.subscription.Subscription;
import com.firstclub.membership.subscription.SubscriptionRepository;
import com.firstclub.membership.subscription.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderEventHandler {

    private final UserOrderSummaryRepository summaryRepository;
    private final OrderRecordRepository orderRecordRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final BenefitService benefitService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public OrderResult handleOrder(Long userId, BigDecimal orderValue, String cohortId) {
        UserOrderSummary summary = summaryRepository.findByUserIdForUpdate(userId)
            .orElseGet(() -> createNewSummary(userId, cohortId));
        summary.setOrderCount(summary.getOrderCount() + 1);
        summary.setTotalOrderValue(summary.getTotalOrderValue().add(orderValue));
        if (cohortId != null) summary.setCohortId(cohortId);
        summaryRepository.save(summary);

        BigDecimal discountPct = BigDecimal.ZERO;
        String appliedTier = "None";
        Optional<Subscription> subOpt = subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE);
        if (subOpt.isPresent()) {
            Subscription sub = subOpt.get();
            appliedTier = sub.getTier().getName();
            List<TierBenefitConfig> benefits = benefitService.getBenefitsForTier(sub.getTier().getId());
            for (TierBenefitConfig b : benefits) {
                if (b.getBenefitType() == BenefitType.EXTRA_DISCOUNT && b.getValue() != null && b.isActive()) {
                    discountPct = b.getValue();
                    break;
                }
            }
        }

        BigDecimal discountAmount = orderValue.multiply(discountPct)
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal finalAmount = orderValue.subtract(discountAmount);

        OrderRecord record = new OrderRecord();
        record.setUserId(userId);
        record.setOriginalAmount(orderValue);
        record.setDiscountPct(discountPct);
        record.setDiscountAmount(discountAmount);
        record.setFinalAmount(finalAmount);
        record.setCohortId(cohortId);
        orderRecordRepository.save(record);

        eventPublisher.publishEvent(new OrderProcessedEvent(userId));

        return new OrderResult(userId, orderValue, discountPct, discountAmount, finalAmount, appliedTier);
    }

    private UserOrderSummary createNewSummary(Long userId, String cohortId) {
        UserOrderSummary s = new UserOrderSummary();
        s.setUserId(userId);
        s.setOrderCount(0);
        s.setTotalOrderValue(BigDecimal.ZERO);
        s.setWindowStartDate(LocalDate.now());
        s.setCohortId(cohortId);
        s.setUpdatedAt(LocalDateTime.now());
        return s;
    }
}
