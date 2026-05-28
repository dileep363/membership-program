package com.firstclub.membership.tier;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TierCriteriaConfigRepository extends JpaRepository<TierCriteriaConfig, Long> {
    List<TierCriteriaConfig> findByTierId(Long tierId);
}
