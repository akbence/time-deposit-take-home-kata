package org.ikigaidigital.timedeposit.domain.policy;

import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;

public class StudentInterestPolicy implements InterestCalculationStrategy {
    @Override public String getPlanType() { return "student"; }
    @Override public double calculateInterest(TimeDeposit deposit, long ageInDays) {
        return ageInDays > 30 && ageInDays < 366 ? deposit.getBalance() * 0.03 / 12 : 0;
    }
}
