package org.ikigaidigital.timedeposit.adapter.out.persistence;

import jakarta.persistence.EntityManager;
import org.ikigaidigital.timedeposit.adapter.out.persistence.entity.TimeDepositJpaEntity;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.ikigaidigital.timedeposit.domain.port.out.TimeDepositRepositoryPort;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class TimeDepositPersistenceAdapter implements TimeDepositRepositoryPort {
    private final TimeDepositSpringDataRepository repository;
    private final TimeDepositPersistenceMapper mapper;
    private final EntityManager entityManager;

    public TimeDepositPersistenceAdapter(TimeDepositSpringDataRepository repository,
                                         TimeDepositPersistenceMapper mapper, EntityManager entityManager) {
        this.repository = repository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public List<TimeDeposit> findAll(int page, int size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "openedDate")
                .and(Sort.by(Sort.Direction.DESC, "id"));
        Page<TimeDepositJpaEntity> selectedPage = repository.findAll(PageRequest.of(page, size, sort));
        List<Integer> ids = selectedPage.getContent().stream().map(TimeDepositJpaEntity::getId).toList();
        if (ids.isEmpty()) {
            return List.of();
        }

        Map<Integer, TimeDepositJpaEntity> fetchedById = repository.findByIdIn(ids).stream()
                .collect(Collectors.toMap(TimeDepositJpaEntity::getId, Function.identity()));
        List<TimeDepositJpaEntity> orderedEntities = ids.stream().map(fetchedById::get).toList();
        return mapper.toDomain(orderedEntities);
    }

    @Override
    public void saveAll(List<TimeDeposit> deposits) {
        List<Integer> ids = deposits.stream().map(TimeDeposit::getId).toList();
        Map<Integer, TimeDeposit> depositsById = deposits.stream()
                .collect(Collectors.toMap(TimeDeposit::getId, Function.identity()));
        List<TimeDepositJpaEntity> entities = repository.findAllById(ids);
        for (TimeDepositJpaEntity entity : entities) {
            TimeDeposit deposit = depositsById.get(entity.getId());
            if (deposit != null) {
                mapper.updateEntity(deposit, entity);
            }
        }
        repository.saveAll(entities);
    }

    @Override
    public List<TimeDeposit> findBatchAfter(int lastId, int batchSize) {
        return repository.findByIdGreaterThanOrderByIdAsc(lastId, Limit.of(batchSize))
                .stream()
                .map(mapper::toDomainWithoutWithdrawals)
                .toList();
    }

    @Override
    public void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
