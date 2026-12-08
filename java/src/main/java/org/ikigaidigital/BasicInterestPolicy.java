package org.ikigaidigital;

public class BasicInterestPolicy implements InterestCalculationStrategy {
    @Override
    public String getPlanType() {
        return "basic";
    }

    @Override
    public double calculateInterest(TimeDeposit deposit, long ageInDays) {
        return ageInDays > 30 ? deposit.getBalance() * 0.01 / 12 : 0;
    }
}
