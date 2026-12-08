package org.ikigaidigital.timedeposit.adapter.out.persistence;

import org.ikigaidigital.timedeposit.adapter.out.persistence.entity.TimeDepositJpaEntity;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.ikigaidigital.timedeposit.domain.port.out.TimeDepositRepositoryPort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class TimeDepositPersistenceAdapter implements TimeDepositRepositoryPort {
    private final TimeDepositSpringDataRepository repository;
    private final TimeDepositPersistenceMapper mapper;

    public TimeDepositPersistenceAdapter(TimeDepositSpringDataRepository repository,
                                         TimeDepositPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<TimeDeposit> findAll() {
        return mapper.toDomain(repository.findAll());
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
}
