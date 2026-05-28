package com.firstclub.membership.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SubscriptionAlreadyActiveException.class)
    public ProblemDetail handleAlreadyActive(SubscriptionAlreadyActiveException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Subscription Already Active");
        return pd;
    }

    @ExceptionHandler(PlanTierPricingNotFoundException.class)
    public ProblemDetail handlePricingNotFound(PlanTierPricingNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Pricing Not Found");
        return pd;
    }

    @ExceptionHandler(SubscriptionNotFoundException.class)
    public ProblemDetail handleSubNotFound(SubscriptionNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Subscription Not Found");
        return pd;
    }

    @ExceptionHandler(InvalidTierTransitionException.class)
    public ProblemDetail handleInvalidTier(InvalidTierTransitionException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Invalid Tier Transition");
        return pd;
    }
}
