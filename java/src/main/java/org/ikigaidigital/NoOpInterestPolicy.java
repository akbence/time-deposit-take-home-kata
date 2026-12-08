package org.ikigaidigital;

public class NoOpInterestPolicy implements InterestCalculationStrategy {
    @Override
    public String getPlanType() {
        return "";
    }

    @Override
    public double calculateInterest(TimeDeposit deposit, long ageInDays) {
        return 0;
    }
}
