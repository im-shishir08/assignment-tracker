
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.MonthlyBudget;

public class BudgetRepository {

    public void saveOrUpdate(MonthlyBudget budget) throws SQLException {

        String sql = """
            INSERT INTO monthly_budgets (year_month, amount)
            VALUES (?, ?)
            ON CONFLICT(year_month)
            DO UPDATE SET amount = excluded.amount
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, budget.getYearMonth());
            statement.setDouble(2, budget.getAmount());

            statement.executeUpdate();
        }
    }

    public MonthlyBudget findByMonth(String yearMonth)
            throws SQLException {

        String sql = """
            SELECT * FROM monthly_budgets
            WHERE year_month = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, yearMonth);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new MonthlyBudget(
                        result.getInt("id"),
                        result.getString("year_month"),
                        result.getDouble("amount")
                    );
                }
            }
        }

        return null;
    }
}
