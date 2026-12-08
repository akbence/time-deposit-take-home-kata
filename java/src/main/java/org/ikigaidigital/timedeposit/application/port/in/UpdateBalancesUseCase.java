package org.ikigaidigital.timedeposit.application.port.in;

import java.time.LocalDate;

public interface UpdateBalancesUseCase {
    void updateBalances();

    void updateBalances(LocalDate asOfDate);
}
