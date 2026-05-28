package com.firstclub.membership.benefit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TierBenefitConfigRepository extends JpaRepository<TierBenefitConfig, Long> {
    List<TierBenefitConfig> findByTierIdAndActiveTrue(Long tierId);
}
