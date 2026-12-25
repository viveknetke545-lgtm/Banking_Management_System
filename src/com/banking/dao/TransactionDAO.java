package com.banking.dao;

import com.banking.database.DatabaseConnection;
import com.banking.model.Transaction;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TransactionDAO {

    public boolean saveTransaction(Transaction transaction) {

        String sql = "INSERT INTO transaction " +
                "(sender_account, receiver_account, transaction_type, " +
                "amount, balance_after) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            if (transaction.getSenderAccount() != null) {
                preparedStatement.setLong(
                        1,
                        transaction.getSenderAccount()
                );
            } else {
                preparedStatement.setNull(
                        1,
                        java.sql.Types.BIGINT
                );
            }

            if (transaction.getReceiverAccount() != null) {
                preparedStatement.setLong(
                        2,
                        transaction.getReceiverAccount()
                );
            } else {
                preparedStatement.setNull(
                        2,
                        java.sql.Types.BIGINT
                );
            }

            preparedStatement.setString(
                    3,
                    transaction.getTransactionType()
            );

            preparedStatement.setDouble(
                    4,
                    transaction.getAmount()
            );

            preparedStatement.setDouble(
                    5,
                    transaction.getBalanceAfter()
            );

            int rowsAffected = preparedStatement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Transaction> getTransactionHistory(long accountNumber) {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transaction " +
                "WHERE sender_account = ? " +
                "OR receiver_account = ? " +
                "ORDER BY transaction_time DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setLong(1, accountNumber);
            preparedStatement.setLong(2, accountNumber);

            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {

                Transaction transaction = new Transaction();

                transaction.setTransactionId(
                        resultSet.getLong("transaction_id")
                );

                long sender = resultSet.getLong("sender_account");

                if (resultSet.wasNull()) {
                    transaction.setSenderAccount(null);
                } else {
                    transaction.setSenderAccount(sender);
                }

                long receiver = resultSet.getLong("receiver_account");

                if (resultSet.wasNull()) {
                    transaction.setReceiverAccount(null);
                } else {
                    transaction.setReceiverAccount(receiver);
                }

                transaction.setTransactionType(
                        resultSet.getString("transaction_type")
                );

                transaction.setAmount(
                        resultSet.getDouble("amount")
                );

                transaction.setBalanceAfter(
                        resultSet.getDouble("balance_after")
                );

                transaction.setTransactionTime(
                        resultSet.getTimestamp("transaction_time")
                                .toLocalDateTime()
                );

                transactions.add(transaction);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }
}