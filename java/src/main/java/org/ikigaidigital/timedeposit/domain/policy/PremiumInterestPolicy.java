package org.ikigaidigital.timedeposit.domain.policy;

import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;

public class PremiumInterestPolicy implements InterestCalculationStrategy {
    @Override public String getPlanType() { return "premium"; }
    @Override public double calculateInterest(TimeDeposit deposit, long ageInDays) {
        return ageInDays > 30 && ageInDays > 45 ? deposit.getBalance() * 0.05 / 12 : 0;
    }
}
