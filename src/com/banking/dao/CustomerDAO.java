package com.banking.dao;

import com.banking.database.DatabaseConnection;
import com.banking.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.banking.exception.DatabaseException;


public class CustomerDAO {
    public boolean createCustomer(Customer customer) {

        String sql = "INSERT INTO customer " +
                "(account_no, name, mobile, email, address, password, balance) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setLong(1, customer.getAccountNumber());
            preparedStatement.setString(2, customer.getCustomerName());
            preparedStatement.setString(3, customer.getPhoneNumber());
            preparedStatement.setString(4, customer.getEmailAddress());
            preparedStatement.setString(5, customer.getCustomerAddress());
            preparedStatement.setString(6, customer.getPassword());
            preparedStatement.setDouble(7, customer.getAccountBalance());

            int rowsAffected = preparedStatement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Database error while creating customer.", e);
        }
    }

    public Customer findCustomer(long accountNumber) {

        String sql = "SELECT * FROM customer WHERE account_no = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setLong(1, accountNumber);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {

                Customer customer = new Customer();

                customer.setAccountNumber(
                        resultSet.getLong("account_no")
                );

                customer.setCustomerName(
                        resultSet.getString("name")
                );

                customer.setPhoneNumber(
                        resultSet.getString("mobile")
                );

                customer.setEmailAddress(
                        resultSet.getString("email")
                );

                customer.setCustomerAddress(
                        resultSet.getString("address")
                );

                customer.setPassword(
                        resultSet.getString("password")
                );

                customer.setAccountBalance(
                        resultSet.getDouble("balance")
                );

                return customer;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Database error while creating customer.", e);
        }
        return null;
    }

    public boolean updateCustomer(Customer customer) {

        String sql = "UPDATE customer " +
                "SET name = ?, mobile = ?, email = ?, address = ? " +
                "WHERE account_no = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, customer.getCustomerName());
            preparedStatement.setString(2, customer.getPhoneNumber());
            preparedStatement.setString(3, customer.getEmailAddress());
            preparedStatement.setString(4, customer.getCustomerAddress());
            preparedStatement.setLong(5, customer.getAccountNumber());

            int rowsAffected = preparedStatement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Database error while creating customer.", e);
        }
    }

    public boolean updateBalance(long accountNumber, double newBalance) {

        String sql = "UPDATE customer " +
                "SET balance = ? " +
                "WHERE account_no = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setDouble(1, newBalance);
            preparedStatement.setLong(2, accountNumber);

            int rowsAffected = preparedStatement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Database error while creating customer.", e);
        }
    }

    public boolean deleteCustomer(long accountNumber) {

        String sql = "DELETE FROM customer WHERE account_no = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setLong(1, accountNumber);

            int rowsAffected = preparedStatement.executeUpdate();

            return rowsAffected > 0;

        }  catch (SQLException e) {
            throw new DatabaseException("Database error while creating customer.", e);
        }
    }

    public Customer login(long accountNumber, String password) {

        String sql = "SELECT * FROM customer " +
                "WHERE account_no = ? AND password = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setLong(1, accountNumber);
            preparedStatement.setString(2, password);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {

                Customer customer = new Customer();

                customer.setAccountNumber(
                        resultSet.getLong("account_no")
                );

                customer.setCustomerName(
                        resultSet.getString("name")
                );

                customer.setPhoneNumber(
                        resultSet.getString("mobile")
                );

                customer.setEmailAddress(
                        resultSet.getString("email")
                );

                customer.setCustomerAddress(
                        resultSet.getString("address")
                );

                customer.setPassword(
                        resultSet.getString("password")
                );

                customer.setAccountBalance(
                        resultSet.getDouble("balance")
                );

                return customer;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Database error while creating customer.", e);
        }

        return null;
    }

    public boolean transferMoney(long senderAccount, long receiverAccount, double amount)
    {
        String debitSql =
                "UPDATE customer " +
                        "SET balance = balance - ? " +
                        "WHERE account_no = ? AND balance >= ?";

        String creditSql =
                "UPDATE customer " +
                        "SET balance = balance + ? " +
                        "WHERE account_no = ?";

        String transactionSql =
                "INSERT INTO transaction " +
                        "(sender_account, receiver_account, transaction_type, " +
                        "amount, balance_after) " +
                        "VALUES (?, ?, ?, ?, ?)";

        Connection connection = null;

        try {
            connection = DatabaseConnection.getConnection();

            // Start transaction
            connection.setAutoCommit(false);

            // 1. Deduct money from sender
            try (PreparedStatement debitStatement =
                         connection.prepareStatement(debitSql)) {

                debitStatement.setDouble(1, amount);
                debitStatement.setLong(2, senderAccount);
                debitStatement.setDouble(3, amount);

                int rowsAffected = debitStatement.executeUpdate();

                if (rowsAffected == 0) {
                    connection.rollback();
                    return false;
                }
            }

            // 2. Add money to receiver
            try (PreparedStatement creditStatement =
                         connection.prepareStatement(creditSql)) {

                creditStatement.setDouble(1, amount);
                creditStatement.setLong(2, receiverAccount);

                int rowsAffected = creditStatement.executeUpdate();

                if (rowsAffected == 0) {
                    connection.rollback();
                    return false;
                }
            }

            // 3. Get sender's new balance
            double senderNewBalance = 0;

            String balanceSql =
                    "SELECT balance FROM customer WHERE account_no = ?";

            try (PreparedStatement balanceStatement =
                         connection.prepareStatement(balanceSql)) {

                balanceStatement.setLong(1, senderAccount);

                ResultSet resultSet =
                        balanceStatement.executeQuery();

                if (resultSet.next()) {
                    senderNewBalance =
                            resultSet.getDouble("balance");
                }
            }

            // 4. Save transaction
            try (PreparedStatement transactionStatement =
                         connection.prepareStatement(transactionSql)) {

                transactionStatement.setLong(1, senderAccount);
                transactionStatement.setLong(2, receiverAccount);
                transactionStatement.setString(3, "TRANSFER");
                transactionStatement.setDouble(4, amount);
                transactionStatement.setDouble(5, senderNewBalance);

                transactionStatement.executeUpdate();
            }

            // 5. Everything successful
            connection.commit();

            return true;

        } catch (SQLException e) {

        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException rollbackException) {
                rollbackException.printStackTrace();
            }
        }

        throw new DatabaseException("Database error while processing transfer.",e);

        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException e) {
                    throw new DatabaseException("Database error while closing connection.",e);
                }
            }
        }
    }
}
