package com.firstclub.membership.tier;

import com.firstclub.membership.plan.MembershipTier;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "tier_criteria_config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TierCriteriaConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CriteriaType criteriaType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CriteriaOperator operator;

    @Column(precision = 10, scale = 2)
    private BigDecimal thresholdValue;

    @Column(nullable = false)
    private int windowDays = 30;

    private String cohortId;
}
