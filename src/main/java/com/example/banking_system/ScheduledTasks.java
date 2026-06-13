package com.example.banking_system;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Manages scheduled tasks for the banking system.
 */
public class ScheduledTasks {
    private final BankSystem bankSystem;
    private final ScheduledExecutorService scheduler;

    /**
     * Constructs a new ScheduledTasks instance for the given BankSystem.
     *
     * @param bankSystem the BankSystem instance to operate on.
     */
    public ScheduledTasks(BankSystem bankSystem) {
        this.bankSystem = bankSystem;
        this.scheduler = Executors.newScheduledThreadPool(1);
    }

    /**
     * Starts a scheduled task that applies a monthly tax to each non-admin user.
     * For demonstration purposes, the task runs every minute.
     */
    public void startMonthlyTaxTask() {
        // Schedule at a fixed rate of 1 minute for testing (adjust for real monthly interval)
        scheduler.scheduleAtFixedRate(() -> {
            bankSystem.applyMonthlyTax();
            System.out.println("Monthly tax task executed.");
        }, 1, 1, TimeUnit.MINUTES);
    }

    /**
     * Stops the scheduler and terminates all scheduled tasks.
     */
    public void shutdown() {
        scheduler.shutdown();
    }
}
