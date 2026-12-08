package org.ikigaidigital.timedeposit.domain.port.out;

import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;

import java.util.List;

public interface TimeDepositRepositoryPort {
    List<TimeDeposit> findAll();

    void saveAll(List<TimeDeposit> deposits);
}
