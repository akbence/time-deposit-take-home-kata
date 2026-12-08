package org.ikigaidigital.timedeposit.domain.model;

import java.time.LocalDate;

public class Withdrawal {
    private final int id;
    private final Double amount;
    private final LocalDate date;

    public Withdrawal(int id, Double amount, LocalDate date) {
        this.id = id;
        this.amount = amount;
        this.date = date;
    }

    public int getId() { return id; }
    public Double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
}
