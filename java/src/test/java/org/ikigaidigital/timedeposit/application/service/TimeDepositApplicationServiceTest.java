package org.ikigaidigital.timedeposit.application.service;

import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.ikigaidigital.timedeposit.domain.model.TimeDepositCalculator;
import org.ikigaidigital.timedeposit.domain.policy.BasicInterestPolicy;
import org.ikigaidigital.timedeposit.domain.policy.NoOpInterestPolicy;
import org.ikigaidigital.timedeposit.domain.port.out.TimeDepositRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositApplicationServiceTest {
    @Test
    void updateWithoutDateUsesTodayFromInjectedClock() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1_000.00, today.minusDays(31));
        InMemoryRepository repository = new InMemoryRepository(List.of(deposit));
        TimeDepositCalculator calculator = new TimeDepositCalculator(
                List.of(new BasicInterestPolicy()), new NoOpInterestPolicy());
        TimeDepositApplicationService service = new TimeDepositApplicationService(repository, calculator,
                Clock.fixed(Instant.parse("2024-02-01T10:00:00Z"), ZoneOffset.UTC));

        service.updateBalances();

        assertThat(deposit.getBalance()).isEqualTo(1_000.83);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(today);
        assertThat(repository.saved).isTrue();
    }

    private static class InMemoryRepository implements TimeDepositRepositoryPort {
        private final List<TimeDeposit> deposits;
        private boolean saved;

        private InMemoryRepository(List<TimeDeposit> deposits) {
            this.deposits = new ArrayList<>(deposits);
        }

        @Override public List<TimeDeposit> findAll() { return deposits; }
        @Override public void saveAll(List<TimeDeposit> deposits) { saved = true; }
    }
}
