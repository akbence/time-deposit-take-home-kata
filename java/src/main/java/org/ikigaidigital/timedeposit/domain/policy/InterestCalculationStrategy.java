package org.ikigaidigital.timedeposit.domain.policy;

import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;

/** Domain policy for calculating a deposit's interest from its plan and age. */
public interface InterestCalculationStrategy {
    String getPlanType();

    double calculateInterest(TimeDeposit deposit, long ageInDays);
}
