package org.ikigaidigital.timedeposit.adapter.out.persistence;

import org.ikigaidigital.timedeposit.adapter.out.persistence.entity.TimeDepositJpaEntity;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TimeDepositPersistenceAdapterTest {
    private final TimeDepositSpringDataRepository repository = mock(TimeDepositSpringDataRepository.class);
    private final TimeDepositPersistenceMapper mapper = mock(TimeDepositPersistenceMapper.class);
    private final TimeDepositPersistenceAdapter adapter = new TimeDepositPersistenceAdapter(repository, mapper);

    @Test
    void findsAndMapsAllDeposits() {
        TimeDepositJpaEntity entity = mock(TimeDepositJpaEntity.class);
        TimeDeposit deposit = new TimeDeposit(3, "premium", 8_000.00, LocalDate.of(2026, 2, 1));
        List<TimeDepositJpaEntity> entities = List.of(entity);
        List<TimeDeposit> deposits = List.of(deposit);
        when(repository.findAll()).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(deposits);

        assertThat(adapter.findAll()).containsExactly(deposit);

        verify(repository).findAll();
        verify(mapper).toDomain(entities);
    }

    @Test
    void updatesExistingEntitiesAndSavesThem() {
        TimeDeposit deposit = new TimeDeposit(3, "premium", 8_033.33,
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 12, 8));
        TimeDepositJpaEntity entity = mock(TimeDepositJpaEntity.class);
        when(entity.getId()).thenReturn(3);
        when(repository.findAllById(List.of(3))).thenReturn(List.of(entity));

        adapter.saveAll(List.of(deposit));

        verify(repository).findAllById(List.of(3));
        verify(mapper).updateEntity(deposit, entity);
        verify(repository).saveAll(List.of(entity));
    }
}
