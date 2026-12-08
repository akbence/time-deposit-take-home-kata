package org.ikigaidigital.timedeposit.domain.port.out;

import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;

import java.util.List;

public interface TimeDepositRepositoryPort {
    List<TimeDeposit> findAll(int page, int size);

    void saveAll(List<TimeDeposit> deposits);

    List<TimeDeposit> findBatchAfter(int lastId, int defaultPageSize);

    void flushAndClear();
}
