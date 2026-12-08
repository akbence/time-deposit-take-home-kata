package org.ikigaidigital.timedeposit.adapter.out.persistence;

import org.ikigaidigital.timedeposit.adapter.out.persistence.entity.TimeDepositJpaEntity;
import org.ikigaidigital.timedeposit.adapter.out.persistence.entity.WithdrawalJpaEntity;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TimeDepositPersistenceMapperTest {
    private final TimeDepositPersistenceMapper mapper = new TimeDepositPersistenceMapper();

    @Test
    void mapsDepositAndWithdrawalsToDomainModel() {
        LocalDate openedDate = LocalDate.of(2026, 1, 10);
        LocalDate lastInterestDate = LocalDate.of(2026, 11, 1);
        LocalDate withdrawalDate = LocalDate.of(2026, 4, 5);
        WithdrawalJpaEntity withdrawal = mock(WithdrawalJpaEntity.class);
        when(withdrawal.getId()).thenReturn(14);
        when(withdrawal.getAmount()).thenReturn(new BigDecimal("125.50"));
        when(withdrawal.getDate()).thenReturn(withdrawalDate);

        TimeDepositJpaEntity entity = mock(TimeDepositJpaEntity.class);
        when(entity.getId()).thenReturn(7);
        when(entity.getPlanType()).thenReturn("student");
        when(entity.getBalance()).thenReturn(new BigDecimal("1234.56"));
        when(entity.getOpenedDate()).thenReturn(openedDate);
        when(entity.getLastInterestAppliedDate()).thenReturn(lastInterestDate);
        when(entity.getWithdrawals()).thenReturn(List.of(withdrawal));

        TimeDeposit deposit = mapper.toDomain(entity);

        assertThat(deposit.getId()).isEqualTo(7);
        assertThat(deposit.getPlanType()).isEqualTo("student");
        assertThat(deposit.getBalance()).isEqualTo(1_234.56);
        assertThat(deposit.getOpenedDate()).isEqualTo(openedDate);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(lastInterestDate);
        assertThat(deposit.getWithdrawals()).hasSize(1);
        assertThat(deposit.getWithdrawals().get(0).getId()).isEqualTo(14);
        assertThat(deposit.getWithdrawals().get(0).getAmount()).isEqualTo(125.50);
        assertThat(deposit.getWithdrawals().get(0).getDate()).isEqualTo(withdrawalDate);
    }

    @Test
    void writesUpdatedBalanceAndLastInterestDateBackToEntity() {
        LocalDate date = LocalDate.of(2026, 12, 8);
        TimeDeposit deposit = new TimeDeposit(7, "basic", 1_000.83, LocalDate.of(2026, 1, 1), date);
        TimeDepositJpaEntity entity = mock(TimeDepositJpaEntity.class);

        mapper.updateEntity(deposit, entity);

        verify(entity).setBalance(new BigDecimal("1000.83"));
        verify(entity).setLastInterestAppliedDate(date);
    }

    @Test
    void mappingForBalanceUpdateDoesNotTouchWithdrawals() {
        TimeDepositJpaEntity entity = mock(TimeDepositJpaEntity.class);
        when(entity.getId()).thenReturn(1);
        when(entity.getBalance()).thenReturn(new BigDecimal("1000.00"));

        mapper.toDomainWithoutWithdrawals(entity);

        verify(entity, never()).getWithdrawals();
    }
}
