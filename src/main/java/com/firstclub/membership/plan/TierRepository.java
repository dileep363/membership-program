package com.firstclub.membership.plan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TierRepository extends JpaRepository<MembershipTier, Long> {
    List<MembershipTier> findByActiveTrueOrderByLevelAsc();
    List<MembershipTier> findByActiveTrueOrderByLevelDesc();
}
