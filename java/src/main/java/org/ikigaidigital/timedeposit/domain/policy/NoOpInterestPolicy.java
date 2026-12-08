package org.ikigaidigital.timedeposit.domain.policy;

import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;

public class NoOpInterestPolicy implements InterestCalculationStrategy {
    @Override public String getPlanType() { return ""; }
    @Override public double calculateInterest(TimeDeposit deposit, long ageInDays) { return 0; }
}
