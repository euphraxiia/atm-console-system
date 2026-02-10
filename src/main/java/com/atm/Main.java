package com.atm;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.atm.dao.AccountDAO;
import com.atm.dao.TransactionDAO;
import com.atm.dao.UserDAO;
import com.atm.exceptions.InsufficientFundsException;
import com.atm.exceptions.InvalidCredentialsException;
import com.atm.exceptions.InvalidCurrencyException;
import com.atm.models.Account;
import com.atm.models.Currency;
import com.atm.models.Transaction;
import com.atm.models.User;
import com.atm.services.ATMService;
import com.atm.services.AuthenticationService;
import com.atm.services.CurrencyService;
import com.atm.utils.CurrencyFormatter;
import com.atm.utils.DatabaseConnection;
import com.atm.utils.InputValidator;

// Console UI for the ATM system
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        try {
            new Main().run();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error in ATM system", e);
        }
    }

    private void run() throws SQLException {
        try (Scanner scanner = new Scanner(System.in)) {
            Connection connection = DatabaseConnection.getInstance().getConnection();
            UserDAO userDAO = new UserDAO(connection);
            AccountDAO accountDAO = new AccountDAO(connection);
            TransactionDAO transactionDAO = new TransactionDAO(connection);
            CurrencyService currencyService = new CurrencyService();
            AuthenticationService authService = new AuthenticationService(userDAO);
            ATMService atmService = new ATMService(connection, accountDAO, transactionDAO, currencyService);

            boolean running = true;
            while (running) {
                printWelcomeMenu();
                int choice = readInt(scanner);
                switch (choice) {
                    case 1 -> handleLogin(scanner, authService, atmService, currencyService);
                    case 2 -> {
                        System.out.println("Goodbye.");
                        running = false;
                    }
                    default -> System.out.println("Please choose 1 or 2.");
                }
            }
        }
    }

    private void printWelcomeMenu() {
        System.out.println("=== Console ATM (ZAR default) ===");
        System.out.println("1. Login");
        System.out.println("2. Exit");
        System.out.print("Choice: ");
    }

    private void handleLogin(Scanner scanner,
                             AuthenticationService authService,
                             ATMService atmService,
                             CurrencyService currencyService) {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        try {
            User user = authService.login(username, password);
            System.out.println("Welcome, " + user.getFullName());
            handleSession(scanner, user, atmService, currencyService, authService);
        } catch (InvalidCredentialsException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    private void handleSession(Scanner scanner,
                               User user,
                               ATMService atmService,
                               CurrencyService currencyService,
                               AuthenticationService authService) {
        try {
            List<Account> accounts = atmService.loadUserAccounts(user.getId());
            if (accounts.isEmpty()) {
                System.out.println("No accounts linked to this user.");
                return;
            }
            int selectedIndex = selectAccount(scanner, accounts);
            if (selectedIndex < 0) {
                return;
            }
            boolean loggedIn = true;
            while (loggedIn) {
                Account current = accounts.get(selectedIndex);
                printMainMenu(current);
                int choice = readInt(scanner);
                switch (choice) {
                    case 1 -> showBalance(current);
                    case 2 -> doDeposit(scanner, atmService, current);
                    case 3 -> doWithdraw(scanner, atmService, current);
                    case 4 -> showTransactions(atmService, current);
                    case 5 -> changeCurrency(scanner, atmService, currencyService, current);
                    case 6 -> {
                        selectedIndex = selectAccount(scanner, accounts);
                        if (selectedIndex < 0) {
                            loggedIn = false;
                        }
                    }
                    case 7 -> {
                        authService.logout(user.getUsername());
                        System.out.println("Logged out.");
                        loggedIn = false;
                    }
                    default -> System.out.println("Choose a valid menu option.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private int selectAccount(Scanner scanner, List<Account> accounts) {
        System.out.println("Select account:");
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            System.out.printf("%d. %s (id=%d, currency=%s)%n",
                    i + 1, a.getAccountType(), a.getId(), a.getCurrency());
        }
        System.out.println("0. Cancel");
        System.out.print("Choice: ");
        int choice = readInt(scanner);
        if (choice == 0) {
            return -1;
        }
        if (!InputValidator.isMenuChoice(choice, 1, accounts.size())) {
            System.out.println("Invalid account choice.");
            return -1;
        }
        return choice - 1;
    }

    private void printMainMenu(Account account) {
        System.out.println();
        System.out.println("=== Account Menu (" + account.getAccountType() + ", " + account.getCurrency() + ") ===");
        System.out.println("1. Check balance");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. View transactions");
        System.out.println("5. Change account currency");
        System.out.println("6. Switch account");
        System.out.println("7. Logout");
        System.out.print("Choice: ");
    }

    private void showBalance(Account account) {
        String formatted = CurrencyFormatter.format(account.getCurrency(), account.getBalance());
        System.out.println("Current balance: " + formatted);
    }

    private void doDeposit(Scanner scanner, ATMService atmService, Account account) {
        try {
            System.out.print("Amount to deposit: ");
            BigDecimal amount = readAmount(scanner);
            atmService.deposit(account.getId(), amount, account.getCurrency());
            System.out.println("Deposit successful.");
        } catch (IllegalArgumentException e) {
            System.out.println("Deposit failed: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error during deposit: " + e.getMessage());
        }
    }

    private void doWithdraw(Scanner scanner, ATMService atmService, Account account) {
        try {
            System.out.print("Amount to withdraw: ");
            BigDecimal amount = readAmount(scanner);
            atmService.withdraw(account.getId(), amount, account.getCurrency());
            System.out.println("Withdrawal successful.");
        } catch (IllegalArgumentException | InsufficientFundsException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error during withdrawal: " + e.getMessage());
        }
    }

    private void showTransactions(ATMService atmService, Account account) {
        try {
            List<Transaction> list = atmService.getRecentTransactions(account.getId());
            if (list.isEmpty()) {
                System.out.println("No transactions yet.");
                return;
            }
            System.out.println("Recent transactions:");
            for (Transaction t : list) {
                String amount = CurrencyFormatter.format(t.getCurrency(), t.getAmount());
                System.out.printf("%s | %-12s | %s | %s%n",
                        t.getTimestamp(),
                        t.getType(),
                        amount,
                        t.getDescription());
            }
        } catch (SQLException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }
    }

    private void changeCurrency(Scanner scanner,
                                ATMService atmService,
                                CurrencyService currencyService,
                                Account account) {
        System.out.println("Available currencies: ZAR, USD, EUR, GBP, JPY");
        System.out.print("Enter new currency code: ");
        String code = scanner.nextLine();
        try {
            Currency newCurrency = currencyService.parseCurrencyCode(code);
            atmService.changeAccountCurrency(account.getId(), newCurrency);
            account.setCurrency(newCurrency);
            System.out.println("Currency updated to " + newCurrency);
        } catch (InvalidCurrencyException e) {
            System.out.println("Invalid currency: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error while changing currency: " + e.getMessage());
        }
    }

    private int readInt(Scanner scanner) {
        String line = scanner.nextLine();
        try {
            return Integer.parseInt(line.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private BigDecimal readAmount(Scanner scanner) {
        String line = scanner.nextLine();
        return InputValidator.parseAmount(line);
    }
}

