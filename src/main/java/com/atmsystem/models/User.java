package com.atmsystem.models;

public class User {
    private String username;
    private String password;
    private String accountNumber; // 👈 obligatorio desde el constructor
    private double balance;

    // Constructor único (obligatorio con cuenta)
    public User(String username, String password, String accountNumber, double balance) {
        this.username = username;
        this.password = password;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    // Getters
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    // Setters (solo para los que pueden cambiar en el futuro)
    public void setPassword(String password) {
        this.password = password;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}
