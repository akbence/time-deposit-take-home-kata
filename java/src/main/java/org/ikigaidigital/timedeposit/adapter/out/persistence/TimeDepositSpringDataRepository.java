package org.ikigaidigital.timedeposit.adapter.out.persistence;

import org.ikigaidigital.timedeposit.adapter.out.persistence.entity.TimeDepositJpaEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimeDepositSpringDataRepository extends JpaRepository<TimeDepositJpaEntity, Integer> {

    @EntityGraph(attributePaths = "withdrawals")
    List<TimeDepositJpaEntity> findByIdIn(List<Integer> ids);

    List<TimeDepositJpaEntity> findByIdGreaterThanOrderByIdAsc(int lastId, Limit of);
}
