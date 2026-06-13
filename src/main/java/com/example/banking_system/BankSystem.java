package com.example.banking_system;
import java.util.*;
import java.io.*;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import java.io.*;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages the backend logic including registration, login, and admin functions.
 * Also provides persistence using Java serialization.
 */
public class BankSystem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, User> users;
    private static final String DATA_FILE = "bankdata.ser";

    /**
     * Constructs a new BankSystem and creates a default admin user.
     * If a saved data file exists, it loads the data instead.
     */
    public BankSystem() {
        BankSystem loaded = loadData();
        if (loaded != null) {
            this.users = loaded.users;
        } else {
            users = new HashMap<>();
            // Default admin user (password is hashed in User constructor)
            users.put("admin", new User("admin", "admin123", true));
        }
    }

    /**
     * Registers a new user.
     *
     * @param username the new user's username
     * @param password the new user's password
     * @param isAdmin  whether the new user is an admin
     * @return true if registration is successful, false if the username already exists
     */
    public boolean registerUser(String username, String password, boolean isAdmin) {
        if (users.containsKey(username)) {
            return false;
        }
        users.put(username, new User(username, password, isAdmin));
        saveData();
        return true;
    }

    /**
     * Authenticates a user with the given credentials.
     *
     * @param username the username
     * @param password the password
     * @return the User object if login is successful, or null if authentication fails
     */
    public User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.authenticate(password)) {
            return user;
        }
        return null;
    }

    /**
     * Retrieves a collection of all registered users.
     *
     * @return collection of users
     */
    public Collection<User> getAllUsers() {
        return users.values();
    }

    /**
     * Admin function: Opens credit for a user by depositing a specified credit amount.
     *
     * @param username     the username of the user
     * @param creditAmount the credit amount to deposit
     * @return true if the operation is successful, false otherwise
     */
    public boolean openCredit(String username, double creditAmount) {
        User user = users.get(username);
        if (user != null && !user.isAdmin() && creditAmount > 0) {
            user.deposit(creditAmount);
            saveData();
            return true;
        }
        return false;
    }

    /**
     * Saves the current state of the BankSystem to a file.
     */
    public void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(this);
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    /**
     * Loads the BankSystem state from a file.
     *
     * @return the loaded BankSystem or null if loading fails.
     */
    public BankSystem loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            return (BankSystem) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No previous data found, starting fresh.");
            return null;
        }
    }
    /**
     * Applies a monthly tax deduction to all non-admin users.
     * For each non-admin user, deducts a fixed tax amount (e.g., 2.0 euros)
     * if the account has sufficient funds. The tax deduction is logged as a withdrawal.
     */
    public void applyMonthlyTax() {
        double taxAmount = 2.0;
        for (User user : users.values()) {
            if (!user.isAdmin()) {
                if (user.getBalance() >= taxAmount) {
                    user.withdraw(taxAmount);
                    // Optionally, you could add a specialized transaction type for tax deductions.
                    System.out.println("Tax of " + taxAmount + " deducted from " + user.getUsername());
                } else {
                    // Optionally, notify that the user has insufficient funds for tax deduction.
                    System.out.println("User " + user.getUsername() + " has insufficient funds for tax deduction.");
                }
            }
        }
        saveData();
    }
}
