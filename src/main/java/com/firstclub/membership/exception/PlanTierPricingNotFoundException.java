package com.firstclub.membership.exception;
public class PlanTierPricingNotFoundException extends RuntimeException {
    public PlanTierPricingNotFoundException(Long planId, Long tierId) {
        super("No active pricing found for plan " + planId + " and tier " + tierId);
    }
}
