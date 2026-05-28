package com.firstclub.membership.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderEventHandlerTest {

    @Mock private UserOrderSummaryRepository summaryRepository;
    @Mock private ApplicationEventPublisher eventPublisher;
    @InjectMocks private OrderEventHandler handler;

    @Test
    void handleOrderShouldIncrementCountAndValue() {
        UserOrderSummary existing = new UserOrderSummary();
        existing.setUserId(42L);
        existing.setOrderCount(3);
        existing.setTotalOrderValue(new BigDecimal("500"));
        existing.setWindowStartDate(LocalDate.now().minusDays(5));
        existing.setUpdatedAt(LocalDateTime.now());

        when(summaryRepository.findByUserIdForUpdate(42L)).thenReturn(Optional.of(existing));
        when(summaryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handler.handleOrder(42L, new BigDecimal("200"), null);

        assertThat(existing.getOrderCount()).isEqualTo(4);
        assertThat(existing.getTotalOrderValue()).isEqualByComparingTo("700");
        verify(eventPublisher).publishEvent(any(OrderProcessedEvent.class));
    }

    @Test
    void handleOrderShouldCreateSummaryIfNotExists() {
        when(summaryRepository.findByUserIdForUpdate(99L)).thenReturn(Optional.empty());
        when(summaryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handler.handleOrder(99L, new BigDecimal("300"), "cohort-A");

        verify(summaryRepository).save(argThat(s ->
            s.getOrderCount() == 1 &&
            s.getTotalOrderValue().compareTo(new BigDecimal("300")) == 0 &&
            "cohort-A".equals(s.getCohortId())
        ));
    }
}
