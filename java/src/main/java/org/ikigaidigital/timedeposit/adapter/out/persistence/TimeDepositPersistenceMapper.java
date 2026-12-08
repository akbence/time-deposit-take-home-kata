package org.ikigaidigital.timedeposit.adapter.out.persistence;

import org.ikigaidigital.timedeposit.adapter.out.persistence.entity.TimeDepositJpaEntity;
import org.ikigaidigital.timedeposit.adapter.out.persistence.entity.WithdrawalJpaEntity;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.ikigaidigital.timedeposit.domain.model.Withdrawal;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class TimeDepositPersistenceMapper {
    public TimeDeposit toDomain(TimeDepositJpaEntity entity) {
        List<Withdrawal> withdrawals = entity.getWithdrawals().stream()
                .map(this::toDomain)
                .toList();
        return new TimeDeposit(entity.getId(), entity.getPlanType(), entity.getBalance().doubleValue(),
                entity.getOpenedDate(), entity.getLastInterestAppliedDate(), withdrawals);
    }

    public List<TimeDeposit> toDomain(List<TimeDepositJpaEntity> entities) {
        return entities.stream().map(this::toDomain).toList();
    }

    public void updateEntity(TimeDeposit domain, TimeDepositJpaEntity entity) {
        entity.setBalance(BigDecimal.valueOf(domain.getBalance()));
        entity.setLastInterestAppliedDate(domain.getLastInterestAppliedDate());
    }

    private Withdrawal toDomain(WithdrawalJpaEntity entity) {
        return new Withdrawal(entity.getId(), entity.getAmount().doubleValue(), entity.getDate());
    }

    public TimeDeposit toDomainWithoutWithdrawals(TimeDepositJpaEntity entity) {
        return new TimeDeposit(entity.getId(), entity.getPlanType(), entity.getBalance().doubleValue(),
                entity.getOpenedDate(), entity.getLastInterestAppliedDate());
    }
}
