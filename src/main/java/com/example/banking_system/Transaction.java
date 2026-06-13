package com.example.banking_system;
import java.io.Serializable;
import java.util.Date;

/**
 * Represents a transaction in the banking system.
 */
class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private String type;
    private double amount;
    private Date date;

    /**
     * Constructs a new Transaction.
     *
     * @param type   the type of transaction (e.g., "Deposit", "Withdrawal")
     * @param amount the amount involved in the transaction
     * @param date
     */
    public Transaction(String type, double amount, Date date) {
        this.type = type;
        this.amount = amount;
        this.date = new Date();
    }

    @Override
    public String toString() {
        return type + " of " + amount + " on " + date;
    }
}