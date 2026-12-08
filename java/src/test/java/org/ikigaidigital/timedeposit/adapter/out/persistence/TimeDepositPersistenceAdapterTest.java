package org.ikigaidigital.timedeposit.adapter.out.persistence;

import jakarta.persistence.EntityManager;
import org.ikigaidigital.timedeposit.adapter.out.persistence.entity.TimeDepositJpaEntity;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class TimeDepositPersistenceAdapterTest {
    private final TimeDepositSpringDataRepository repository = mock(TimeDepositSpringDataRepository.class);
    private final TimeDepositPersistenceMapper mapper = mock(TimeDepositPersistenceMapper.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final TimeDepositPersistenceAdapter adapter = new TimeDepositPersistenceAdapter(repository, mapper, entityManager);

    @Test
    void findsAndMapsAllDeposits() {
        TimeDepositJpaEntity entity = mock(TimeDepositJpaEntity.class);
        TimeDeposit deposit = new TimeDeposit(3, "premium", 8_000.00, LocalDate.of(2026, 2, 1));
        List<TimeDepositJpaEntity> entities = List.of(entity);
        List<TimeDeposit> deposits = List.of(deposit);
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(entities));
        when(entity.getId()).thenReturn(3);
        when(repository.findByIdIn(List.of(3))).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(deposits);

        assertThat(adapter.findAll(0, 500)).containsExactly(deposit);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isZero();
        assertThat(pageable.getValue().getPageSize()).isEqualTo(500);
        assertThat(pageable.getValue().getSort().getOrderFor("openedDate").getDirection())
                .isEqualTo(org.springframework.data.domain.Sort.Direction.DESC);
        assertThat(pageable.getValue().getSort().getOrderFor("id").getDirection())
                .isEqualTo(org.springframework.data.domain.Sort.Direction.DESC);
        verify(repository).findByIdIn(List.of(3));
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
