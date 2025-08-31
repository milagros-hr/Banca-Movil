package com.atmsystem.models;

import java.util.Date;

public class Transaction {
    private String type;   // "Depósito", "Retiro", "Transferencia"
    private double amount;
    private Date date;

    public Transaction(String type, double amount) {
        this.type = type;
        this.amount = amount;
        this.date = new Date(); // Fecha actual
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public Date getDate() {
        return date;
    }
}
