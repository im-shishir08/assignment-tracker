
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.Transaction;

public class TransactionRepository {

    public void save(Transaction transaction) throws SQLException {

        String sql = """
            INSERT INTO transactions
            (transaction_type, amount, category, transaction_date, description)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, transaction.getTransactionType());
            statement.setDouble(2, transaction.getAmount());
            statement.setString(3, transaction.getCategory());
            statement.setString(4, transaction.getTransactionDate());
            statement.setString(5, transaction.getDescription());

            statement.executeUpdate();
        }
    }

    public List<Transaction> findAll() throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = """
            SELECT * FROM transactions
            ORDER BY transaction_date DESC, id DESC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                transactions.add(mapTransaction(result));
            }
        }

        return transactions;
    }

    public List<Transaction> findByMonth(String yearMonth)
            throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = """
            SELECT * FROM transactions
            WHERE substr(transaction_date, 1, 7) = ?
            ORDER BY transaction_date DESC, id DESC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, yearMonth);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    transactions.add(mapTransaction(result));
                }
            }
        }

        return transactions;
    }

    public Transaction findById(int id) throws SQLException {

        String sql = "SELECT * FROM transactions WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapTransaction(result);
                }
            }
        }

        return null;
    }

    public void update(Transaction transaction) throws SQLException {

        String sql = """
            UPDATE transactions
            SET transaction_type = ?,
                amount = ?,
                category = ?,
                transaction_date = ?,
                description = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, transaction.getTransactionType());
            statement.setDouble(2, transaction.getAmount());
            statement.setString(3, transaction.getCategory());
            statement.setString(4, transaction.getTransactionDate());
            statement.setString(5, transaction.getDescription());
            statement.setInt(6, transaction.getId());

            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {

        String sql = "DELETE FROM transactions WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    public double getTotal(String type, String yearMonth)
            throws SQLException {

        String sql = """
            SELECT COALESCE(SUM(amount), 0)
            FROM transactions
            WHERE transaction_type = ?
            AND substr(transaction_date, 1, 7) = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, type);
            statement.setString(2, yearMonth);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getDouble(1);
                }
            }
        }

        return 0;
    }

    private Transaction mapTransaction(ResultSet result)
            throws SQLException {

        return new Transaction(
            result.getInt("id"),
            result.getString("transaction_type"),
            result.getDouble("amount"),
            result.getString("category"),
            result.getString("transaction_date"),
            result.getString("description")
        );
    }
}
