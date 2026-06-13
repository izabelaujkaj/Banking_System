package com.example.banking_system;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// ---------------------- JavaFX Application ------------------------------


import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * JavaFX application for the Banking System.
 */
public class BankingApp extends Application {

    private Stage primaryStage;
    private final BankSystem bankSystem = new BankSystem();
    private ScheduledTasks scheduledTasks;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        // Pre-register demo users (if not already present)
        bankSystem.registerUser("admin", "admin", true);

        // Initialize and start the scheduled tax deduction task
        scheduledTasks = new ScheduledTasks(bankSystem);
        scheduledTasks.startMonthlyTaxTask();

        showLoginScene();
    }

    @Override
    public void stop() {
        // Shutdown scheduled tasks when the application stops
        if (scheduledTasks != null) {
            scheduledTasks.shutdown();
        }
    }

    /**
     * Displays the login scene with options to log in or register.
     */
    private void showLoginScene() {
        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        Button loginButton = new Button("Login");
        Button signUpButton = new Button("Sign Up");

        HBox buttonBox = new HBox(10, loginButton, signUpButton);
        VBox vbox = new VBox(10, usernameLabel, usernameField, passwordLabel, passwordField, buttonBox);
        vbox.setPadding(new Insets(20));

        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            User user = bankSystem.login(username, password);
            if (user == null) {
                new Alert(Alert.AlertType.ERROR, "Invalid credentials!", ButtonType.OK).showAndWait();
            } else {
                if (user.isAdmin()) {
                    showAdminScene(user);
                } else {
                    showUserScene(user);
                }
            }
        });

        signUpButton.setOnAction(e -> showSignUpScene());

        Scene scene = new Scene(vbox, 300, 220);
        primaryStage.setTitle("Banking System - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Displays the sign-up scene to register new non-admin users.
     */
    private void showSignUpScene() {
        Label infoLabel = new Label("Register New Account (Non-Admin Only)");
        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        Button registerButton = new Button("Register");
        Button backButton = new Button("Back");

        VBox vbox = new VBox(10, infoLabel, usernameLabel, usernameField, passwordLabel, passwordField, registerButton, backButton);
        vbox.setPadding(new Insets(20));

        registerButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            if (username.isEmpty() || password.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Please fill in all fields.", ButtonType.OK).showAndWait();
                return;
            }
            boolean success = bankSystem.registerUser(username, password, false);
            if (success) {
                new Alert(Alert.AlertType.INFORMATION, "Registration successful!", ButtonType.OK).showAndWait();
                showLoginScene();
            } else {
                new Alert(Alert.AlertType.ERROR, "Username already exists!", ButtonType.OK).showAndWait();
            }
        });

        backButton.setOnAction(e -> showLoginScene());

        Scene scene = new Scene(vbox, 300, 250);
        primaryStage.setTitle("Banking System - Sign Up");
        primaryStage.setScene(scene);
    }

    /**
     * Displays the admin dashboard, showing non-admin users and allowing credit operations.
     *
     * @param adminUser the logged-in admin user
     */
    private void showAdminScene(User adminUser) {
        Label adminLabel = new Label("Welcome Admin: " + adminUser.getUsername());
        Button refreshButton = new Button("Refresh User List");
        ListView<String> userListView = new ListView<>();

        // Refresh the list of users
        refreshButton.setOnAction(e -> {
            userListView.getItems().clear();
            for (User user : bankSystem.getAllUsers()) {
                if (!user.isAdmin()) {
                    userListView.getItems().add(user.getUsername() + " - Balance: " + user.getBalance());
                }
            }
        });
        refreshButton.fire();

        // Credit functionality for selected user
        Label creditLabel = new Label("Credit Amount:");
        TextField creditField = new TextField();
        Button openCreditButton = new Button("Open Credit");

        openCreditButton.setOnAction(e -> {
            String selected = userListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.ERROR, "Select a user first!", ButtonType.OK).showAndWait();
                return;
            }
            String selectedUsername = selected.split(" - ")[0];
            double creditAmount;
            try {
                creditAmount = Double.parseDouble(creditField.getText());
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Invalid credit amount", ButtonType.OK).showAndWait();
                return;
            }
            if (bankSystem.openCredit(selectedUsername, creditAmount)) {
                new Alert(Alert.AlertType.INFORMATION, "Credit opened successfully!", ButtonType.OK).showAndWait();
                refreshButton.fire();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to open credit.", ButtonType.OK).showAndWait();
            }
        });

        VBox creditBox = new VBox(5, creditLabel, creditField, openCreditButton);
        VBox adminLayout = new VBox(10, adminLabel, refreshButton, userListView, creditBox);
        adminLayout.setPadding(new Insets(20));

        Scene scene = new Scene(adminLayout, 600, 400);
        primaryStage.setTitle("Banking System - Admin Dashboard");
        primaryStage.setScene(scene);
    }

    /**
     * Displays the user dashboard, allowing deposits, withdrawals, and viewing transaction history.
     *
     * @param user the logged-in user
     */
    private void showUserScene(User user) {
        Label welcomeLabel = new Label("Welcome, " + user.getUsername());
        Label balanceLabel = new Label("Balance: " + user.getBalance());
        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");
        Button refreshTransactions = new Button("Refresh Transactions");
        ListView<String> transactionList = new ListView<>();

        depositButton.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Deposit");
            dialog.setHeaderText("Enter amount to deposit:");
            dialog.showAndWait().ifPresent(amountStr -> {
                try {
                    double amount = Double.parseDouble(amountStr);
                    user.deposit(amount);
                    balanceLabel.setText("Balance: " + user.getBalance());
                    refreshTransactions.fire();
                    bankSystem.saveData();
                } catch (NumberFormatException ex) {
                    new Alert(Alert.AlertType.ERROR, "Invalid amount", ButtonType.OK).showAndWait();
                }
            });
        });

        withdrawButton.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Withdraw");
            dialog.setHeaderText("Enter amount to withdraw:");
            dialog.showAndWait().ifPresent(amountStr -> {
                try {
                    double amount = Double.parseDouble(amountStr);
                    if (user.withdraw(amount)) {
                        balanceLabel.setText("Balance: " + user.getBalance());
                        refreshTransactions.fire();
                        bankSystem.saveData();
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Insufficient funds or invalid amount", ButtonType.OK).showAndWait();
                    }
                } catch (NumberFormatException ex) {
                    new Alert(Alert.AlertType.ERROR, "Invalid amount", ButtonType.OK).showAndWait();
                }
            });
        });

        refreshTransactions.setOnAction(e -> {
            transactionList.getItems().clear();
            for (Transaction t : user.getTransactions()) {
                transactionList.getItems().add(t.toString());
            }
        });
        refreshTransactions.fire();

        VBox userLayout = new VBox(10, welcomeLabel, balanceLabel, depositButton, withdrawButton, refreshTransactions, transactionList);
        userLayout.setPadding(new Insets(20));

        Scene scene = new Scene(userLayout, 600, 400);
        primaryStage.setTitle("Banking System - User Dashboard");
        primaryStage.setScene(scene);
    }
}
