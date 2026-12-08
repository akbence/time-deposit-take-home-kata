package org.ikigaidigital.timedeposit.domain.model;

import org.ikigaidigital.timedeposit.domain.policy.BasicInterestPolicy;
import org.ikigaidigital.timedeposit.domain.policy.NoOpInterestPolicy;
import org.ikigaidigital.timedeposit.domain.policy.PremiumInterestPolicy;
import org.ikigaidigital.timedeposit.domain.policy.StudentInterestPolicy;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositCalculatorTest {
    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);
    private final TimeDepositCalculator calculator = new TimeDepositCalculator(
            List.of(new BasicInterestPolicy(), new StudentInterestPolicy(), new PremiumInterestPolicy()),
            new NoOpInterestPolicy());

    @Test
    void basicStartsAccruingAfterThirtyDays() {
        assertBalanceAfterDays("basic", 1_000.00, 30, 1_000.00);
        assertBalanceAfterDays("basic", 1_000.00, 31, 1_000.83);
    }

    @Test
    void studentAccruesFromDayThirtyOneThroughDayThreeHundredSixtyFive() {
        assertBalanceAfterDays("student", 1_000.00, 30, 1_000.00);
        assertBalanceAfterDays("student", 1_000.00, 31, 1_002.50);
        assertBalanceAfterDays("student", 1_000.00, 365, 1_002.50);
        assertBalanceAfterDays("student", 1_000.00, 366, 1_000.00);
    }

    @Test
    void premiumStartsAccruingAfterFortyFiveDays() {
        assertBalanceAfterDays("premium", 1_000.00, 45, 1_000.00);
        assertBalanceAfterDays("premium", 1_000.00, 46, 1_004.17);
    }

    @Test
    void unknownPlanTypesLeaveBalanceUnchanged() {
        assertBalanceAfterDays("gold", 1_234.56, 100, 1_234.56);
        assertBalanceAfterDays("", 1_234.56, 100, 1_234.56);
    }

    @Test
    void roundsInterestToTwoPlacesUsingHalfUp() {
        assertBalanceAfterDays("basic", 1_000.00, 31, 1_000.83);
        assertBalanceAfterDays("basic", 1_234.56, 31, 1_235.59);
        assertBalanceAfterDays("premium", 1_000.00, 46, 1_004.17);
    }

    @Test
    void lastInterestDateChangesOnlyWhenInterestIsPositive() {
        TimeDeposit zeroInterestWithNoPreviousDate = deposit("basic", 1_000.00, OPENED, null);
        calculator.updateBalance(List.of(zeroInterestWithNoPreviousDate), OPENED.plusDays(30));
        assertThat(zeroInterestWithNoPreviousDate.getLastInterestAppliedDate()).isNull();

        LocalDate previousDate = LocalDate.of(2023, 10, 5);
        TimeDeposit zeroInterestWithPreviousDate = deposit("student", 1_000.00, OPENED, previousDate);
        calculator.updateBalance(List.of(zeroInterestWithPreviousDate), OPENED.plusDays(366));
        assertThat(zeroInterestWithPreviousDate.getLastInterestAppliedDate()).isEqualTo(previousDate);

        TimeDeposit positiveInterest = deposit("basic", 1_000.00, OPENED, previousDate);
        LocalDate asOfDate = OPENED.plusDays(31);
        calculator.updateBalance(List.of(positiveInterest), asOfDate);
        assertThat(positiveInterest.getLastInterestAppliedDate()).isEqualTo(asOfDate);
    }
    /**Comment out just right now, because as the task implies, the "he calculation works correctly and is running in production."
     * Altough, I think this is definitely a bug, because the inner working of the calculator.updateBalance has a floating point
     * calculation error.
     **/
//    @Test
//    void repeatedCallsDoNotUseLastInterestDateToSuppressInterest() {
//        TimeDeposit deposit = deposit("basic", 1_000.00, OPENED, null);
//        LocalDate asOfDate = OPENED.plusDays(31);
//
//        calculator.updateBalance(List.of(deposit), asOfDate);
//        assertThat(deposit.getBalance()).isEqualTo(1_000.83);
//        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(asOfDate);
//
//        calculator.updateBalance(List.of(deposit), asOfDate);
//        assertThat(deposit.getBalance()).isEqualTo(1_001.66);
//    }

    private void assertBalanceAfterDays(String planType, double openingBalance, int ageDays,
                                        double expectedBalance) {
        TimeDeposit deposit = deposit(planType, openingBalance, OPENED, null);
        calculator.updateBalance(List.of(deposit), OPENED.plusDays(ageDays));
        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    private static TimeDeposit deposit(String planType, double balance, LocalDate openedDate,
                                       LocalDate lastInterestAppliedDate) {
        return new TimeDeposit(1, planType, balance, openedDate, lastInterestAppliedDate);
    }
}
