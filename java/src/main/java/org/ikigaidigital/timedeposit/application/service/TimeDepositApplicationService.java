package org.ikigaidigital.timedeposit.application.service;

import org.ikigaidigital.timedeposit.application.port.in.GetAllTimeDepositsUseCase;
import org.ikigaidigital.timedeposit.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.ikigaidigital.timedeposit.domain.model.TimeDepositCalculator;
import org.ikigaidigital.timedeposit.domain.port.out.TimeDepositRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TimeDepositApplicationService implements GetAllTimeDepositsUseCase, UpdateBalancesUseCase {
    private static final int DEFAULT_PAGE_SIZE = 500;
    private static final int MAX_PAGE_SIZE = 500;
    private final TimeDepositRepositoryPort repository;
    private final TimeDepositCalculator calculator;

    public TimeDepositApplicationService(TimeDepositRepositoryPort repository,
                                         TimeDepositCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeDeposit> getAllTimeDeposits() {
        return getAllTimeDeposits(0, DEFAULT_PAGE_SIZE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeDeposit> getAllTimeDeposits(int page, int size) {
        int boundedPage = Math.max(page, 0);
        int boundedSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        return repository.findAll(boundedPage, boundedSize);
    }

    @Override
    @Transactional
    public void updateBalances(LocalDate asOfDate) {
        int lastId = 0;
        List<TimeDeposit> deposits;

        while (!(deposits = repository.findBatchAfter(lastId, DEFAULT_PAGE_SIZE)).isEmpty()) {
            lastId = deposits.get(deposits.size() - 1).getId();
            calculator.updateBalance(deposits, asOfDate);
            repository.saveAll(deposits);
            repository.flushAndClear();
        }
    }
}
