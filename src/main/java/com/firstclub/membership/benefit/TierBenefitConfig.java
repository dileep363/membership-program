package com.firstclub.membership.benefit;

import com.firstclub.membership.plan.MembershipTier;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "tier_benefit_config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TierBenefitConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BenefitType benefitType;

    @Column(name = "benefit_value", precision = 10, scale = 2)
    private BigDecimal value;

    @Column(nullable = false)
    private boolean active = true;
}
