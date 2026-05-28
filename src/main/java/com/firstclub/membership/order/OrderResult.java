package com.firstclub.membership.order;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class OrderResult {
    private Long userId;
    private BigDecimal originalAmount;
    private BigDecimal discountPct;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String appliedTier;
}
