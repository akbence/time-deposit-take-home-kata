package org.ikigaidigital.timedeposit.application.port.in;

import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;

import java.util.List;

public interface GetAllTimeDepositsUseCase {
    List<TimeDeposit> getAllTimeDeposits();

    List<TimeDeposit> getAllTimeDeposits(int page, int size);
}
