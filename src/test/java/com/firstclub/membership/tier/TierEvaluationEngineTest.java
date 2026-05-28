package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;
import com.firstclub.membership.order.UserOrderSummaryRepository;
import com.firstclub.membership.plan.MembershipTier;
import com.firstclub.membership.plan.TierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TierEvaluationEngineTest {

    @Mock private TierRepository tierRepository;
    @Mock private TierCriteriaConfigRepository criteriaConfigRepository;
    @Mock private UserOrderSummaryRepository orderSummaryRepository;
    @Mock private TierCriteriaFactory criteriaFactory;
    @InjectMocks private TierEvaluationEngine engine;

    private MembershipTier silver;
    private MembershipTier gold;
    private UserOrderSummary summary;

    @BeforeEach
    void setUp() {
        silver = new MembershipTier(1L, "SILVER", 1, true);
        gold = new MembershipTier(2L, "GOLD", 2, true);

        summary = new UserOrderSummary();
        summary.setUserId(42L);
        summary.setOrderCount(10);
        summary.setTotalOrderValue(new BigDecimal("3000"));
        summary.setWindowStartDate(LocalDate.now().minusDays(10));
        summary.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void evaluateShouldReturnGoldWhenOrderCountMeetsOrCriteria() {
        TierCriteriaConfig goldCriteria = new TierCriteriaConfig();
        goldCriteria.setTier(gold);
        goldCriteria.setCriteriaType(CriteriaType.ORDER_COUNT);
        goldCriteria.setOperator(CriteriaOperator.OR);
        goldCriteria.setThresholdValue(new BigDecimal("5"));
        goldCriteria.setWindowDays(30);

        when(orderSummaryRepository.findByUserId(42L)).thenReturn(Optional.of(summary));
        when(tierRepository.findByActiveTrueOrderByLevelDesc()).thenReturn(List.of(gold, silver));
        when(criteriaConfigRepository.findByTierId(2L)).thenReturn(List.of(goldCriteria));
        when(criteriaFactory.getStrategy(CriteriaType.ORDER_COUNT)).thenReturn(new OrderCountCriteria());

        MembershipTier result = engine.evaluate(42L);

        assertThat(result.getName()).isEqualTo("GOLD");
    }

    @Test
    void evaluateShouldReturnSilverWhenNoSummaryExists() {
        when(orderSummaryRepository.findByUserId(99L)).thenReturn(Optional.empty());
        when(tierRepository.findByActiveTrueOrderByLevelDesc()).thenReturn(List.of(gold, silver));
        when(criteriaConfigRepository.findByTierId(2L)).thenReturn(List.of());
        when(criteriaConfigRepository.findByTierId(1L)).thenReturn(List.of());

        MembershipTier result = engine.evaluate(99L);

        assertThat(result.getName()).isEqualTo("SILVER");
    }
}
