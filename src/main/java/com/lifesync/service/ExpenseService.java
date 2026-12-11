
package com.lifesync.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import com.lifesync.model.MonthlyBudget;
import com.lifesync.model.Transaction;
import com.lifesync.repository.BudgetRepository;
import com.lifesync.repository.TransactionRepository;

public class ExpenseService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public ExpenseService() {
        transactionRepository = new TransactionRepository();
        budgetRepository = new BudgetRepository();
    }

    public void addTransaction(Transaction transaction)
            throws SQLException {

        validateTransaction(transaction);
        transactionRepository.save(transaction);
    }

    public void updateTransaction(Transaction transaction)
            throws SQLException {

        validateTransaction(transaction);
        transactionRepository.update(transaction);
    }

    public void deleteTransaction(int id) throws SQLException {
        transactionRepository.delete(id);
    }

    public List<Transaction> getAllTransactions()
            throws SQLException {

        return transactionRepository.findAll();
    }

    public List<Transaction> getMonthlyTransactions(String yearMonth)
            throws SQLException {

        validateMonth(yearMonth);
        return transactionRepository.findByMonth(yearMonth);
    }

    public double getMonthlyIncome(String yearMonth)
            throws SQLException {

        validateMonth(yearMonth);
        return transactionRepository.getTotal("INCOME", yearMonth);
    }

    public double getMonthlyExpense(String yearMonth)
            throws SQLException {

        validateMonth(yearMonth);
        return transactionRepository.getTotal("EXPENSE", yearMonth);
    }

    public double getMonthlyBalance(String yearMonth)
            throws SQLException {

        return getMonthlyIncome(yearMonth)
                - getMonthlyExpense(yearMonth);
    }

    public void setMonthlyBudget(String yearMonth, double amount)
            throws SQLException {

        validateMonth(yearMonth);

        if (amount < 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException(
                "Budget must be a valid non-negative amount."
            );
        }

        budgetRepository.saveOrUpdate(
            new MonthlyBudget(yearMonth, amount)
        );
    }

    public double getMonthlyBudget(String yearMonth)
            throws SQLException {

        validateMonth(yearMonth);

        MonthlyBudget budget =
            budgetRepository.findByMonth(yearMonth);

        return budget == null ? 0 : budget.getAmount();
    }

    private void validateTransaction(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException("Transaction is required.");
        }

        if (!"INCOME".equals(transaction.getTransactionType())
                && !"EXPENSE".equals(transaction.getTransactionType())) {
            throw new IllegalArgumentException(
                "Transaction type must be INCOME or EXPENSE."
            );
        }

        if (transaction.getAmount() <= 0
                || !Double.isFinite(transaction.getAmount())) {
            throw new IllegalArgumentException(
                "Amount must be greater than zero."
            );
        }

        if (transaction.getCategory() == null
                || transaction.getCategory().isBlank()) {
            throw new IllegalArgumentException("Category is required.");
        }

        if (transaction.getTransactionDate() == null) {
            throw new IllegalArgumentException("Date is required.");
        }

        try {
            LocalDate.parse(transaction.getTransactionDate());
        } catch (Exception e) {
            throw new IllegalArgumentException(
                "Date must use YYYY-MM-DD format."
            );
        }
    }

    private void validateMonth(String yearMonth) {

        try {
            YearMonth.parse(yearMonth);
        } catch (Exception e) {
            throw new IllegalArgumentException(
                "Month must use YYYY-MM format."
            );
        }
    }
}
