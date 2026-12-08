package org.ikigaidigital.timedeposit.application.service;

import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.ikigaidigital.timedeposit.domain.model.TimeDepositCalculator;
import org.ikigaidigital.timedeposit.domain.policy.BasicInterestPolicy;
import org.ikigaidigital.timedeposit.domain.policy.NoOpInterestPolicy;
import org.ikigaidigital.timedeposit.domain.port.out.TimeDepositRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositApplicationServiceTest {
    @Test
    void updateBalancesUsesProvidedDate() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1_000.00, today.minusDays(31));
        InMemoryRepository repository = new InMemoryRepository(List.of(deposit));
        TimeDepositCalculator calculator = new TimeDepositCalculator(
                List.of(new BasicInterestPolicy()), new NoOpInterestPolicy());
        TimeDepositApplicationService service = new TimeDepositApplicationService(repository, calculator);

        service.updateBalances(today);

        assertThat(deposit.getBalance()).isEqualTo(1_000.83);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(today);
        assertThat(repository.saved).isTrue();
    }

    @Test
    void pagedListCapsPageSizeAtFiveHundred() {
        InMemoryRepository repository = new InMemoryRepository(List.of());
        TimeDepositCalculator calculator = new TimeDepositCalculator(
                List.of(new BasicInterestPolicy()), new NoOpInterestPolicy());
        TimeDepositApplicationService service = new TimeDepositApplicationService(repository, calculator);

        service.getAllTimeDeposits(2, 900);

        assertThat(repository.lastPage).isEqualTo(2);
        assertThat(repository.lastPageSize).isEqualTo(500);
    }

    private static class InMemoryRepository implements TimeDepositRepositoryPort {
        private final List<TimeDeposit> deposits;
        private boolean saved;
        private int lastPage;
        private int lastPageSize;

        private InMemoryRepository(List<TimeDeposit> deposits) {
            this.deposits = new ArrayList<>(deposits);
        }

        @Override public List<TimeDeposit> findAll(int page, int size) {
            lastPage = page;
            lastPageSize = size;
            return deposits;
        }
        @Override public void saveAll(List<TimeDeposit> deposits) { saved = true; }

        @Override
        public List<TimeDeposit> findBatchAfter(int lastId, int defaultPageSize) {
            return deposits.stream()
                    .filter(deposit -> deposit.getId() > lastId)
                    .limit(defaultPageSize)
                    .toList();
        }

        @Override
        public void flushAndClear() {

        }
    }
}
