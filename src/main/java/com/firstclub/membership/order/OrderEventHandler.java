package com.firstclub.membership.order;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderEventHandler {

    private final UserOrderSummaryRepository summaryRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void handleOrder(Long userId, BigDecimal orderValue, String cohortId) {
        UserOrderSummary summary = summaryRepository.findByUserIdForUpdate(userId)
            .orElseGet(() -> createNewSummary(userId, cohortId));

        summary.setOrderCount(summary.getOrderCount() + 1);
        summary.setTotalOrderValue(summary.getTotalOrderValue().add(orderValue));
        if (cohortId != null) {
            summary.setCohortId(cohortId);
        }
        summaryRepository.save(summary);

        eventPublisher.publishEvent(new OrderProcessedEvent(userId));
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
