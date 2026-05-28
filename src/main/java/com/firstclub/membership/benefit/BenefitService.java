package com.firstclub.membership.benefit;

import com.firstclub.membership.plan.MembershipTier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BenefitService {

    private final TierBenefitConfigRepository benefitConfigRepository;

    public List<TierBenefitConfig> getBenefitsForTier(Long tierId) {
        return benefitConfigRepository.findByTierIdAndActiveTrue(tierId);
    }

    @Transactional
    public TierBenefitConfig addBenefit(MembershipTier tier, BenefitType benefitType, BigDecimal value) {
        TierBenefitConfig config = new TierBenefitConfig();
        config.setTier(tier);
        config.setBenefitType(benefitType);
        config.setValue(value);
        config.setActive(true);
        return benefitConfigRepository.save(config);
    }
}
