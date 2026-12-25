package com.banking.service;

import com.banking.dao.CustomerDAO;
import com.banking.dao.TransactionDAO;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;

import java.util.List;

public class CustomerService {

    private CustomerDAO customerDAO;
    private TransactionDAO transactionDAO;

    public CustomerService() {
        customerDAO = new CustomerDAO();
        transactionDAO = new TransactionDAO();
    }

    // Create customer
    public boolean createCustomer(Customer customer) {
        return customerDAO.createCustomer(customer);
    }

    // Find customer
    public Customer findCustomer(long accountNumber) {
        return customerDAO.findCustomer(accountNumber);
    }

    // Update customer
    public boolean updateCustomer(Customer customer) {
        return customerDAO.updateCustomer(customer);
    }

    // Delete customer
    public boolean deleteCustomer(long accountNumber) {
        return customerDAO.deleteCustomer(accountNumber);
    }

    // Login
    public Customer login(long accountNumber, String password) {
        return customerDAO.login(accountNumber, password);
    }

    // Deposit money
    public boolean deposit(long accountNumber, double amount) {

        // Validate amount
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }

        // Find customer
        Customer customer = customerDAO.findCustomer(accountNumber);

        if (customer == null) {
            System.out.println("Account not found.");
            return false;
        }

        // Calculate new balance
        double newBalance =
                customer.getAccountBalance() + amount;

        // Update customer balance
        boolean balanceUpdated =
                customerDAO.updateBalance(accountNumber, newBalance);

        if (!balanceUpdated) {
            System.out.println("Failed to update balance.");
            return false;
        }

        // Create transaction object
        Transaction transaction = new Transaction();

        transaction.setSenderAccount(null);
        transaction.setReceiverAccount(accountNumber);
        transaction.setTransactionType("DEPOSIT");
        transaction.setAmount(amount);
        transaction.setBalanceAfter(newBalance);

        // Save transaction
        boolean transactionSaved =
                transactionDAO.saveTransaction(transaction);

        if (!transactionSaved) {
            System.out.println("Balance updated but transaction could not be saved.");
            return false;
        }

        return true;
    }

    public boolean withdraw(long accountNumber, double amount) {

        // 1. Validate amount
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }

        // 2. Find customer
        Customer customer = customerDAO.findCustomer(accountNumber);

        if (customer == null) {
            throw new AccountNotFoundException(
                    "Account " + accountNumber + " not found."
            );
        }

        // 3. Check sufficient balance
        double currentBalance = customer.getAccountBalance();

        if (amount > currentBalance) {
            throw new InsufficientBalanceException("Insufficient balance! Available balance: ₹" + currentBalance);
        }

        // 4. Calculate new balance
        double newBalance = currentBalance - amount;

        // 5. Update balance in database
        boolean balanceUpdated =
                customerDAO.updateBalance(accountNumber, newBalance);

        if (!balanceUpdated) {
            System.out.println("Failed to update balance.");
            return false;
        }

        // 6. Create transaction
        Transaction transaction = new Transaction();

        transaction.setSenderAccount(accountNumber);
        transaction.setReceiverAccount(null);
        transaction.setTransactionType("WITHDRAWAL");
        transaction.setAmount(amount);
        transaction.setBalanceAfter(newBalance);

        // 7. Save transaction
        boolean transactionSaved =
                transactionDAO.saveTransaction(transaction);

        if (!transactionSaved) {
            System.out.println(
                    "Balance updated but transaction could not be saved."
            );
            return false;
        }
        return true;
    }

    public boolean transferMoney(long senderAccount,
                                 long receiverAccount,
                                 double amount) {

        // 1. Check amount
        if (amount <= 0) {
            throw new InvalidAmountException("Transfer amount must be greater than zero.");
        }

        // 2. Sender and receiver cannot be same
        if (senderAccount == receiverAccount) {
            System.out.println("Sender and receiver accounts cannot be same.");
            return false;
        }

        // 3. Check sender
        Customer sender =
                customerDAO.findCustomer(senderAccount);

        if (sender == null) {
            throw new AccountNotFoundException(
                    "Sender account " + senderAccount + " not found."
            );
        }

        // 4. Check receiver
        Customer receiver =
                customerDAO.findCustomer(receiverAccount);

        if (receiver == null) {
            throw new AccountNotFoundException(
                    "Receiver account " + receiverAccount + " not found."
            );
        }

        // 5. Check balance
        if (amount > sender.getAccountBalance()) {
            throw new InsufficientBalanceException("Insufficient balance! Available balance: ₹" + sender.getAccountBalance());
        }

        // 6. Perform transfer
        return customerDAO.transferMoney(
                senderAccount,
                receiverAccount,
                amount
        );
    }

    public List<Transaction> getTransactionHistory(long accountNumber) {

        return transactionDAO.getTransactionHistory(accountNumber);
    }
}