import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.io.*;
import java.time.LocalDateTime;

// Abstract Account class
abstract class Account {
    protected String accountNumber;
    protected double balance;
    protected String accountHolderName;

    public Account(String accountNumber, String accountHolderName, double balance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
    }

    public abstract void deposit(double amount);
    public abstract boolean withdraw(double amount);

    public double getBalance() {
        return balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }
}

// CheckingAccount class
class CheckingAccount extends Account {
    private double overdraftLimit;

    public CheckingAccount(String accountNumber, String accountHolderName, double balance, double overdraftLimit) {
        super(accountNumber, accountHolderName, balance);
        this.overdraftLimit = overdraftLimit;
    }

    public void deposit(double amount) {
        if (amount > 0) balance += amount;
    }

    public boolean withdraw(double amount) {
        if (balance + overdraftLimit >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}

// SavingsAccount class
class SavingsAccount extends Account {
    private double interestRate;

    public SavingsAccount(String accountNumber, String accountHolderName, double balance, double interestRate) {
        super(accountNumber, accountHolderName, balance);
        this.interestRate = interestRate;
    }

    public void applyInterest() {
        balance += balance * interestRate;
    }

    public void deposit(double amount) {
        if (amount > 0) balance += amount;
    }

    public boolean withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}

// User class
class User {
    private String userID;
    private String pin;
    private boolean isLocked = false;
    private java.util.List<Account> accounts = new java.util.ArrayList<>();
    private int failedAttempts = 0;

    public User(String userID, String pin) {
        this.userID = userID;
        this.pin = pin;
    }

    public boolean authenticate(String enteredPin) {
        if (isLocked) return false;
        if (this.pin.equals(enteredPin)) {
            failedAttempts = 0;
            return true;
        } else {
            failedAttempts++;
            if (failedAttempts >= 3) isLocked = true;
            return false;
        }
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public java.util.List<Account> getAccounts() {
        return accounts;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void unlock() {
        isLocked = false;
        failedAttempts = 0;
    }

    public String getUserID() {
        return userID;
    }

    public void setPIN(String newPIN) {
        this.pin = newPIN;
    }
}

// Transaction class
class Transaction {
    String transactionID;
    String accountNumber;
    double amount;
    String transactionType;
    LocalDateTime timestamp;

    public Transaction(String transactionID, String accountNumber, double amount, String transactionType) {
        this.transactionID = transactionID;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.transactionType = transactionType;
        this.timestamp = LocalDateTime.now();
    }

    public String toString() {
        return timestamp + " | " + transactionType + " | Account: " + accountNumber + " | Amount: $" + amount;
    }
}

// ATM class
class ATM {
    private java.util.List<User> users = new java.util.ArrayList<>();
    private java.util.List<Transaction> transactions = new java.util.ArrayList<>();

    public void addUser(User user) {
        users.add(user);
    }

    public User login(String userID, String pin) {
        for (User user : users) {
            if (user.getUserID().equals(userID)) {
                if (user.authenticate(pin)) return user;
            }
        }
        return null;
    }

    public void performTransaction(User user, String accountNumber, String type, double amount) {
        for (Account acc : user.getAccounts()) {
            if (acc.getAccountNumber().equals(accountNumber)) {
                boolean success = false;
                switch (type.toLowerCase()) {
                    case "deposit":
                        acc.deposit(amount);
                        success = true;
                        break;
                    case "withdraw":
                        success = acc.withdraw(amount);
                        break;
                }
                if (success) {
                    Transaction t = new Transaction(UUID.randomUUID().toString(), accountNumber, amount, type);
                    transactions.add(t);
                }
                break;
            }
        }
    }

    public void viewTransactionHistory(String accountNumber) {
        for (Transaction t : transactions) {
            if (t.accountNumber.equals(accountNumber)) {
                System.out.println(t);
            }
        }
    }

    public void transfer(User user, String fromAccount, String toAccount, double amount) {
        Account src = null, dest = null;
        for (Account acc : user.getAccounts()) {
            if (acc.getAccountNumber().equals(fromAccount)) src = acc;
            if (acc.getAccountNumber().equals(toAccount)) dest = acc;
        }
        if (src != null && dest != null && src.withdraw(amount)) {
            dest.deposit(amount);
            Transaction t = new Transaction(UUID.randomUUID().toString(), fromAccount, amount, "transfer-out");
            transactions.add(t);
            t = new Transaction(UUID.randomUUID().toString(), toAccount, amount, "transfer-in");
            transactions.add(t);
        }
    }

    public void saveToFile() throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter("transactions.txt"));
        for (Transaction t : transactions) {
            writer.write(t.toString());
            writer.newLine();
        }
        writer.close();
    }

    public java.util.List<User> getUsers() {
        return users;
    }

    public java.util.List<Transaction> getTransactions() {
        return transactions;
    }
}

// Admin class
class Admin {
    public void createAccount(User user, Account account) {
        user.addAccount(account);
    }

    public void resetPIN(User user, String newPin) {
        user.setPIN(newPin);
    }

    public void unlockAccount(User user) {
        user.unlock();
    }

    public void generateReport(java.util.List<Transaction> transactions) {
        double totalDeposits = 0, totalWithdrawals = 0;
        for (Transaction t : transactions) {
            if (t.transactionType.equalsIgnoreCase("deposit")) totalDeposits += t.amount;
            else if (t.transactionType.equalsIgnoreCase("withdraw")) totalWithdrawals += t.amount;
        }
        System.out.println("Total Deposits: $" + totalDeposits);
        System.out.println("Total Withdrawals: $" + totalWithdrawals);
    }
}

// ATMLoginGUI class
class ATMLoginGUI {
    private JFrame frame;
    private JTextField userIdField;
    private JPasswordField pinField;
    public ATMLoginGUI(ATM atm) {
        frame = new JFrame("ATM Login");
        frame.setSize(300, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 2));

        panel.add(new JLabel("User ID:"));
        userIdField = new JTextField();
        panel.add(userIdField);

        panel.add(new JLabel("PIN:"));
        pinField = new JPasswordField();
        panel.add(pinField);

        JButton loginButton = new JButton("Login");
        panel.add(loginButton);

        loginButton.addActionListener(e -> {
            String userId = userIdField.getText();
            String pin = new String(pinField.getPassword());
            User user = atm.login(userId, pin);
            if (user != null) {
                JOptionPane.showMessageDialog(frame, "Login successful");
                frame.dispose();
                new ATMUserDashboard(atm, user);
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid credentials or account locked");
            }
        });

        frame.add(panel);
        frame.setVisible(true);
    }
}

// ATMUserDashboard class
class ATMUserDashboard {
    private JFrame frame;

    public ATMUserDashboard(ATM atm, User user) {
        frame = new JFrame("ATM Dashboard - " + user.getUserID());
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        for (Account acc : user.getAccounts()) {
            panel.add(new JLabel("Account: " + acc.getAccountNumber() + " | Balance: $" + acc.getBalance()));
        }

        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        JButton transferBtn = new JButton("Transfer");

        depositBtn.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Deposit clicked"));
        withdrawBtn.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Withdraw clicked"));
        transferBtn.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Transfer clicked"));

        panel.add(depositBtn);
        panel.add(withdrawBtn);
        panel.add(transferBtn);

        frame.add(panel);
        frame.setVisible(true);
    }
}

// Main class
class Main {
    public static void main(String[] args) {
        ATM atm = new ATM();
        User user = new User("12345", "1234");
        Account account = new CheckingAccount("CHK001", "John Doe", 1000.0, 200.0);
        user.addAccount(account);
        atm.addUser(user);
        SwingUtilities.invokeLater(() -> new ATMLoginGUI(atm));
    }
}
