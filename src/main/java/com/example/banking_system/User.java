package com.example.banking_system;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Represents a user in the banking system.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String passwordHash;
    private double balance;
    private List<Transaction> transactions;
    private boolean isAdmin;

    /**
     * Constructs a new User with a hashed password.
     *
     * @param username the user's username
     * @param password the user's plain text password, which will be hashed
     * @param isAdmin  flag indicating if the user is an admin
     */
    public User(String username, String password, boolean isAdmin) {
        this.username = username;
        // Hash the plain text password before storing it
        this.passwordHash = SecurityUtils.hashPassword(password);
        this.isAdmin = isAdmin;
        this.balance = 0;
        this.transactions = new ArrayList<>();
    }

    public String getUsername() {
        return username;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    /**
     * Authenticates the user by comparing the hashed input password to the stored hash.
     *
     * @param password the plain text password to verify
     * @return true if the password matches, false otherwise
     */
    public boolean authenticate(String password) {
        String hashedInput = SecurityUtils.hashPassword(password);
        return this.passwordHash.equals(hashedInput);
    }

    public double getBalance() {
        return balance;
    }

    /**
     * Deposits a specified amount into the user's account and logs the transaction.
     *
     * @param amount the amount to deposit
     */
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            transactions.add(new Transaction("Deposit", amount, new Date()));
        }
    }

    /**
     * Withdraws a specified amount from the user's account if sufficient funds exist.
     *
     * @param amount the amount to withdraw
     * @return true if the withdrawal was successful, false otherwise
     */
    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            transactions.add(new Transaction("Withdrawal", amount, new Date()));
            return true;
        }
        return false;
    }

    /**
     * Returns the list of transactions.
     *
     * @return list of transactions
     */
    public List<Transaction> getTransactions() {
        return transactions;
    }
}
