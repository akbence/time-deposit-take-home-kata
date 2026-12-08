package org.ikigaidigital;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TimeDepositCalculator {
    private final Map<String, InterestCalculationStrategy> strategies;
    private final InterestCalculationStrategy fallbackStrategy;

    public TimeDepositCalculator() {
        this(List.of(new BasicInterestPolicy(), new StudentInterestPolicy(), new PremiumInterestPolicy()),
                new NoOpInterestPolicy());
    }

    public TimeDepositCalculator(List<InterestCalculationStrategy> strategies,
                                 InterestCalculationStrategy fallbackStrategy) {
        this.strategies = strategies.stream().collect(Collectors.toUnmodifiableMap(
                InterestCalculationStrategy::getPlanType, Function.identity()));
        this.fallbackStrategy = fallbackStrategy;
    }

    public void updateBalance(List<TimeDeposit> xs, LocalDate asOfDate) {
        for (TimeDeposit deposit : xs) {
            long age = ChronoUnit.DAYS.between(deposit.getOpenedDate(), asOfDate);
            InterestCalculationStrategy strategy = strategies.getOrDefault(deposit.getPlanType(), fallbackStrategy);
            double interest = strategy.calculateInterest(deposit, age);

            double a2d = deposit.getBalance()
                    + (new BigDecimal(interest).setScale(2, RoundingMode.HALF_UP)).doubleValue();
            deposit.setBalance(a2d);
            if (interest > 0) {
                deposit.setLastInterestAppliedDate(asOfDate);
            }
        }
    }
}
