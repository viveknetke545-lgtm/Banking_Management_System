package com.banking;

import com.banking.exception.DatabaseException;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.service.CustomerService;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;
import java.util.InputMismatchException;

import java.util.List;
import java.util.Scanner;

public class BankingMenu {
    private CustomerService customerService;
    private Scanner scanner;

    public BankingMenu()
    {
        customerService = new CustomerService();
        scanner = new Scanner(System.in);
    }

    public void start()
    {
        System.out.println("=================================");
        System.out.println("    WELCOME TO BANKING SYSTEM   ");
        System.out.println("=================================");

        loginMenu();
    }

    private void loginMenu()
    {
        while(true)
        {
            long accountNumber;

            try{
                System.out.print("Enter account number: ");
                accountNumber = scanner.nextLong();
            }catch(InputMismatchException e){
                System.out.println("Invalid account number please enter numbers only");
                scanner.nextLine();
                return;
            }

            scanner.nextLine();

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            Customer customer = customerService.login(accountNumber,password);

            if(customer == null) {
                System.out.println("Invalid Account Number or Password");
                continue;
            }

            System.out.println();
            System.out.println("Login Successful");
            System.out.println("Welcome "+ customer.getCustomerName());

            customerMenu(customer);

            System.out.println();
            System.out.println("You have been logged out.");
            System.out.println("Please login again.");
        }
    }

    public void customerMenu( Customer customer)
    {
        while(true)
        {
            System.out.println();
            System.out.println("======== CUSTOMER MENU ========");
            System.out.println("1.Check Balance");
            System.out.println("2.Deposit Money");
            System.out.println("3.Withdraw Money");
            System.out.println("4.Transfer Money");
            System.out.println("5.Transaction History");
            System.out.println("6.Update Profile");
            System.out.println("7.Logout");
            System.out.println("===============================");

            System.out.print("Enter your choice: ");
            int choice;

            try{
                choice = scanner.nextInt();
            }catch(InputMismatchException e){
                System.out.println("invalid input ! please enter number.");
                scanner.nextLine();
                continue;
            }

            switch(choice)
            {
                case 1:
                    checkBalance(customer);
                    break;

                case 2:
                    depositMoney(customer);
                    break;

                case 3:
                    withdrawMoney(customer);
                    break;

                case 4:
                    transferMoney(customer);
                    break;

                case 5:
                    transactionHistory(customer);
                    break;

                case 6:
                    updateProfile(customer);
                    break;

                case 7:
                    System.out.println("Logout Successfully");
                    return;

                default:
                    System.out.println("Invalid Choice");
            }
        }
    }

    private void checkBalance( Customer customer)
    {
        Customer updatedCustomer = customerService.findCustomer(customer.getAccountNumber());

        System.out.println("Current Balance: ₹ "+ updatedCustomer.getAccountBalance());

    }

    private void depositMoney(Customer customer)
    {
        System.out.print("Enter deposit amount: ");
        double amount;

        try{
            amount = scanner.nextDouble();
        }catch(InputMismatchException e){
            System.out.println("Invalid amount please enter valid number");
            scanner.nextLine();
            return;
        }

        try {
            boolean result = customerService.deposit(
                    customer.getAccountNumber(),
                    amount
            );

            if (result) {
                System.out.println("Deposit Successful");
            } else {
                System.out.println("Deposit Failed..!");
            }

        } catch (InvalidAmountException e) {
            System.out.println(e.getMessage());

        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());

        } catch (DatabaseException e) {
            System.out.println("Unable to process deposit due to a database error.");
        }
    }

    private void withdrawMoney(Customer customer) {

        System.out.print("Enter withdrawal amount: ");

        double amount;

        // Handle invalid input
        try {
            amount = scanner.nextDouble();
        } catch (InputMismatchException e) {

            System.out.println(
                    "Invalid amount! Please enter a valid number."
            );

            scanner.nextLine();
            return;
        }

        try {

            boolean result =
                    customerService.withdraw(
                            customer.getAccountNumber(),
                            amount
                    );

            if (result) {
                System.out.println("Withdrawal successful!");
            } else {
                System.out.println("Withdrawal failed!");
            }

        } catch(InsufficientBalanceException e) {
            System.out.println(e.getMessage());

        } catch(AccountNotFoundException e) {
            System.out.println(e.getMessage());

        }catch(InvalidAmountException e){
            System.out.println(e.getMessage());
        }catch (DatabaseException e) {
            System.out.println("Unable to process withdrawal due to a database error.");
        }
    }

    private void transferMoney(Customer customer) {

        System.out.print("Enter receiver account number: ");

        long receiverAccount;

        try {
            receiverAccount = scanner.nextLong();
        } catch (InputMismatchException e) {

            System.out.println(
                    "Invalid account number! Please enter numbers only."
            );

            scanner.nextLine();

            return;
        }

        System.out.print("Enter transfer amount: ");

        double amount;

        try {
            amount = scanner.nextDouble();
        } catch (InputMismatchException e) {

            System.out.println(
                    "Invalid amount! Please enter a number."
            );

            scanner.nextLine();

            return;
        }

        try {

            boolean result = customerService.transferMoney(
                    customer.getAccountNumber(),
                    receiverAccount,
                    amount
            );

            if (result) {
                System.out.println("Transfer Successful");
            } else {
                System.out.println("Transfer Failed..!");
            }

        } catch (InvalidAmountException e) {

            System.out.println(e.getMessage());

        } catch (AccountNotFoundException e) {

            System.out.println(e.getMessage());

        } catch (InsufficientBalanceException e) {

            System.out.println(e.getMessage());

        } catch (DatabaseException e) {

            System.out.println(
                    "Unable to process transfer due to a database error."
            );
        }
    }

    private void transactionHistory(Customer customer) {

        List<Transaction> transactions =
                customerService.getTransactionHistory(
                        customer.getAccountNumber()
                );

        if (transactions.isEmpty()) {

            System.out.println("No transactions found.");
            return;
        }

        System.out.println();
        System.out.println("========== TRANSACTION HISTORY ==========");

        for (Transaction transaction : transactions) {

            System.out.println(
                    "Transaction ID: "
                            + transaction.getTransactionId()
            );

            System.out.println(
                    "Type: "
                            + transaction.getTransactionType()
            );

            System.out.println(
                    "Amount: ₹"
                            + transaction.getAmount()
            );

            System.out.println(
                    "Sender: "
                            + transaction.getSenderAccount()
            );

            System.out.println(
                    "Receiver: "
                            + transaction.getReceiverAccount()
            );

            System.out.println(
                    "Balance After: ₹"
                            + transaction.getBalanceAfter()
            );

            System.out.println(
                    "Time: "
                            + transaction.getTransactionTime()
            );

            System.out.println("-----------------------------------------");
        }
    }

    private void updateProfile(Customer customer) {

        scanner.nextLine();

        System.out.print("Enter new name: ");
        String name = scanner.nextLine();

        System.out.print("Enter new mobile number: ");
        String mobile = scanner.nextLine();

        System.out.print("Enter new email: ");
        String email = scanner.nextLine();

        System.out.print("Enter new address: ");
        String address = scanner.nextLine();

        customer.setCustomerName(name);
        customer.setPhoneNumber(mobile);
        customer.setEmailAddress(email);
        customer.setCustomerAddress(address);

        boolean result =
                customerService.updateCustomer(customer);

        if (result) {
            System.out.println("Profile updated successfully!");
        } else {
            System.out.println("Profile update failed!");
        }
    }
}
