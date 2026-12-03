# ATM Management System (Java)

A Java desktop application that models the core of a bank ATM. It has an object-oriented account model, PIN authentication with lockout, deposits, withdrawals, transfers, a transaction log and a Swing login screen. I built it for my **Object-Oriented Programming (Java)** course at Effat University (Spring 2025).

![Login, success dialog and dashboard](docs/screenshots/03-dashboard.png)

## Problem and solution

The goal was to apply core OOP ideas (abstraction, inheritance, polymorphism and encapsulation) to a realistic domain. The system splits the ATM into small classes, each with one responsibility, and connects them to a Swing GUI.

## Features

- **Account hierarchy:** abstract `Account` with two subclasses
  - `CheckingAccount` allows withdrawals down to an overdraft limit
  - `SavingsAccount` blocks overdrafts and can apply interest
- **Authentication:** user ID + PIN, and the user is **locked after 3 failed attempts**
- **Transactions:** deposit, withdraw and transfer between a user's own accounts. Each successful operation is logged with a UUID and a timestamp
- **Admin operations:** create accounts, reset a PIN, unlock a user, print a deposit/withdrawal report
- **Persistence:** export the transaction log to `transactions.txt`
- **Swing GUI:** login window and a dashboard listing the user's accounts and balances

## Screenshots

| Login | Login successful | Dashboard |
|---|---|---|
| ![Login](docs/screenshots/01-login.png) | ![Success](docs/screenshots/02-login-success.png) | ![Dashboard](docs/screenshots/03-dashboard.png) |

## Class design

```
Account (abstract)          User ── has many ── Account
 ├── CheckingAccount         │
 └── SavingsAccount          ATM ── manages ── User, Transaction
                             Admin ── operates on ── User, Transaction
Transaction                  ATMLoginGUI → ATMUserDashboard   (Swing)
Main  (entry point, creates a demo user)
```

## How to run

Requires JDK 11 or newer.

```bash
javac -d out src/ATM.java
java -cp out Main
```

Demo login: **User ID** `12345`, **PIN** `1234`. This user has one checking account (CHK001, balance $1,000, overdraft $200).

## Current status

The banking logic (deposit, withdraw, overdraft, transfer, interest, lockout, unlock and the transaction log) works when called from code. In the GUI, the **Deposit / Withdraw / Transfer buttons are placeholders** that only show a message, and the balance list does not refresh. Wiring the buttons to `ATM.performTransaction()` and `ATM.transfer()` is the natural next step.

## Project structure

```
├── src/ATM.java              All classes (model, ATM service, admin, Swing UI, Main)
└── docs/screenshots/         Screenshots of the running app
```

## Tech

Java · Swing · OOP (abstraction, inheritance, polymorphism, encapsulation) · File I/O

## Author

**Albaraa Sait** · Portfolio case study: <https://saitalbaraa.github.io/project.html?id=atm-management-system>
