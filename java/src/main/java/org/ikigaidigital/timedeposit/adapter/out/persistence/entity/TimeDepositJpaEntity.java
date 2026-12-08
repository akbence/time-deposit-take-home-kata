package org.ikigaidigital.timedeposit.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "time_deposits")
public class TimeDepositJpaEntity {
    @Id
    private Integer id;

    @Column(name = "plan_type", nullable = false)
    private String planType;

    @Column(name = "opened_date", nullable = false)
    private LocalDate openedDate;

    @Column(name = "last_interest_applied_date")
    private LocalDate lastInterestAppliedDate;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @OneToMany(mappedBy = "timeDeposit", fetch = FetchType.LAZY)
    private List<WithdrawalJpaEntity> withdrawals = new ArrayList<>();

    protected TimeDepositJpaEntity() { }

    public Integer getId() { return id; }
    public String getPlanType() { return planType; }
    public LocalDate getOpenedDate() { return openedDate; }
    public LocalDate getLastInterestAppliedDate() { return lastInterestAppliedDate; }
    public BigDecimal getBalance() { return balance; }
    public List<WithdrawalJpaEntity> getWithdrawals() { return withdrawals; }

    public void setId(Integer id) { this.id = id; }
    public void setPlanType(String planType) { this.planType = planType; }
    public void setOpenedDate(LocalDate openedDate) { this.openedDate = openedDate; }
    public void setLastInterestAppliedDate(LocalDate date) { this.lastInterestAppliedDate = date; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
