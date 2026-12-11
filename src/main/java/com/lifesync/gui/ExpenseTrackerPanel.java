
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.Transaction;
import com.lifesync.service.ExpenseService;

public class ExpenseTrackerPanel extends JPanel {

    private final ExpenseService expenseService;

    private JTable transactionTable;
    private DefaultTableModel tableModel;

    private JLabel incomeLabel;
    private JLabel expenseLabel;
    private JLabel balanceLabel;
    private JLabel budgetLabel;

    private JComboBox<String> monthBox;

    private final Color BACKGROUND = Theme.BG;
    private final Color PANEL = Theme.SURFACE;
    private final Color ACCENT = Theme.ACCENT;
    private final Color TEXT = Theme.TEXT;
    private final Color MUTED = Theme.MUTED;
    private final Color SELECTION = Theme.SELECTION;
    private final Color GRID = Theme.BORDER;

    private static final String[] CATEGORIES = {
        "Food", "Transport", "Education", "Shopping",
        "Health", "Entertainment", "Bills", "Salary",
        "Freelance", "Gift", "Other"
    };

    public ExpenseTrackerPanel() {
        expenseService = new ExpenseService();

        setLayout(new BorderLayout(12, 12));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        createHeader();
        createSummary();
        createBottomPanel();

        refreshData();
    }

    private void createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Expense Tracker");
        title.setFont(Theme.font(Font.BOLD, 25));
        title.setForeground(TEXT);

        JPanel monthPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 5)
        );
        monthPanel.setOpaque(false);

        JLabel monthLabel = new JLabel("Month:");
        monthLabel.setForeground(MUTED);
        monthLabel.setFont(Theme.font(Font.PLAIN, 13));

        monthBox = new JComboBox<>();

        YearMonth currentMonth = YearMonth.now();

        for (int i = 0; i < 24; i++) {
            monthBox.addItem(currentMonth.minusMonths(i).toString());
        }

        monthBox.setBackground(PANEL);
        monthBox.setForeground(TEXT);
        monthBox.setFont(Theme.font(Font.PLAIN, 13));

        monthBox.addActionListener(e -> refreshData());

        monthPanel.add(monthLabel);
        monthPanel.add(monthBox);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(monthPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void createSummary() {
        JPanel summaryPanel = new JPanel(
            new GridLayout(1, 4, 12, 0)
        );
        summaryPanel.setOpaque(false);
        summaryPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 0, 10, 0)
        );

        incomeLabel = new JLabel("৳0.00");
        expenseLabel = new JLabel("৳0.00");
        balanceLabel = new JLabel("৳0.00");
        budgetLabel = new JLabel("৳0.00");

        summaryPanel.add(createSummaryCard("Total Income", incomeLabel));
        summaryPanel.add(createSummaryCard("Total Expense", expenseLabel));
        summaryPanel.add(createSummaryCard("Balance", balanceLabel));
        summaryPanel.add(createSummaryCard("Monthly Budget", budgetLabel));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);

        centerPanel.add(summaryPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[]{
                "ID", "Type", "Amount", "Category", "Date", "Description"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new HoverTable(tableModel);
        styleTable(transactionTable);

        transactionTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        transactionTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        transactionTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        transactionTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        transactionTable.getColumnModel().getColumn(4).setPreferredWidth(110);
        transactionTable.getColumnModel().getColumn(5).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.getViewport().setBackground(PANEL);
        scrollPane.setBorder(RoundedBorder.of(GRID));

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBackground(PANEL);

        card.setBorder(BorderFactory.createCompoundBorder(
            RoundedBorder.of(GRID),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.PLAIN, 13));
        titleLabel.setForeground(MUTED);

        valueLabel.setFont(Theme.font(Font.BOLD, 20));
        valueLabel.setForeground(ACCENT);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void styleTable(JTable table) {
        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setGridColor(GRID);
        table.setRowHeight(38);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        table.getTableHeader().setBackground(Theme.SURFACE_ALT);
        table.getTableHeader().setForeground(ACCENT);
        table.getTableHeader().setFont(
            Theme.font(Font.BOLD, 13)
        );
        table.getTableHeader().setReorderingAllowed(false);
    }

    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );
        bottomPanel.setOpaque(false);

        JButton addButton = createButton("Add Transaction");
        JButton editButton = createButton("Edit Selected");
        JButton deleteButton = createButton("Delete Selected");
        JButton budgetButton = createButton("Set Monthly Budget");
        JButton refreshButton = createButton("Refresh");

        addButton.addActionListener(e -> openTransactionDialog(null));
        editButton.addActionListener(e -> editSelectedTransaction());
        deleteButton.addActionListener(e -> deleteSelectedTransaction());
        budgetButton.addActionListener(e -> setBudget());
        refreshButton.addActionListener(e -> refreshData());

        bottomPanel.add(addButton);
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(budgetButton);
        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setBackground(PANEL);
        button.setForeground(ACCENT);
        button.setFont(Theme.font(Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            RoundedBorder.of(GRID),
            BorderFactory.createEmptyBorder(9, 15, 9, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void styleInput(JTextField field) {
        field.setBackground(PANEL);
        field.setForeground(TEXT);
        field.setCaretColor(ACCENT);
        field.setFont(Theme.font(Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            RoundedBorder.of(GRID),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setBackground(PANEL);
        combo.setForeground(TEXT);
        combo.setFont(Theme.font(Font.PLAIN, 13));
    }

    private void styleForm(JPanel form) {
        form.setBackground(PANEL);

        for (java.awt.Component component : form.getComponents()) {
            if (component instanceof JLabel) {
                component.setForeground(TEXT);
            } else if (component instanceof JTextField) {
                styleInput((JTextField) component);
            } else if (component instanceof JComboBox) {
                styleCombo((JComboBox<String>) component);
            }
        }
    }

    private void openTransactionDialog(Transaction existing) {
        JTextField amountField = new JTextField(15);

        JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"EXPENSE", "INCOME"}
        );

        JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);

        DatePickerField dateField = new DatePickerField(
            LocalDate.now().toString(), 15
        );

        JTextField descriptionField = new JTextField(15);

        if (existing != null) {
            amountField.setText(String.valueOf(existing.getAmount()));
            typeBox.setSelectedItem(existing.getTransactionType());
            categoryBox.setSelectedItem(existing.getCategory());
            dateField.setText(existing.getTransactionDate());
            descriptionField.setText(
                existing.getDescription() == null
                    ? "" : existing.getDescription()
            );
        }

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));

        form.add(new JLabel("Transaction Type:"));
        form.add(typeBox);

        form.add(new JLabel("Amount (৳):"));
        form.add(amountField);

        form.add(new JLabel("Category:"));
        form.add(categoryBox);

        form.add(new JLabel("Date:"));
        form.add(dateField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        styleForm(form);
        styleInput(amountField);
        styleInput(dateField.getTextField());
        styleInput(descriptionField);
        styleCombo(typeBox);
        styleCombo(categoryBox);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            existing == null ? "Add Transaction" : "Edit Transaction",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double amount = Double.parseDouble(
                amountField.getText().trim()
            );

            Transaction transaction = new Transaction(
                existing == null ? 0 : existing.getId(),
                (String) typeBox.getSelectedItem(),
                amount,
                (String) categoryBox.getSelectedItem(),
                dateField.getText().trim(),
                descriptionField.getText().trim()
            );

            if (existing == null) {
                expenseService.addTransaction(transaction);
            } else {
                expenseService.updateTransaction(transaction);
            }

            refreshData();

            JOptionPane.showMessageDialog(
                this,
                "Transaction saved successfully."
            );

        } catch (NumberFormatException e) {
            showError("Please enter a valid amount.");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void editSelectedTransaction() {
        int viewRow = transactionTable.getSelectedRow();

        if (viewRow == -1) {
            showError("Please select a transaction first.");
            return;
        }

        int row = transactionTable.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(row, 0);

        try {
            List<Transaction> transactions =
                expenseService.getMonthlyTransactions(getSelectedMonth());

            for (Transaction transaction : transactions) {
                if (transaction.getId() == id) {
                    openTransactionDialog(transaction);
                    return;
                }
            }

            showError("Selected transaction was not found.");

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void deleteSelectedTransaction() {
        int viewRow = transactionTable.getSelectedRow();

        if (viewRow == -1) {
            showError("Please select a transaction first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this transaction?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int row = transactionTable.convertRowIndexToModel(viewRow);
            int id = (int) tableModel.getValueAt(row, 0);

            expenseService.deleteTransaction(id);
            refreshData();

            JOptionPane.showMessageDialog(
                this,
                "Transaction deleted successfully."
            );

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void setBudget() {
        JTextField budgetField = new JTextField(15);
        styleInput(budgetField);

        JPanel form = new JPanel(new GridLayout(1, 2, 8, 8));
        form.add(new JLabel("Monthly Budget (৳):"));
        form.add(budgetField);
        styleForm(form);
        styleInput(budgetField);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Set Monthly Budget",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double amount = Double.parseDouble(
                budgetField.getText().trim()
            );

            expenseService.setMonthlyBudget(
                getSelectedMonth(), amount
            );

            refreshData();

            JOptionPane.showMessageDialog(
                this,
                "Monthly budget saved successfully."
            );

        } catch (NumberFormatException e) {
            showError("Please enter a valid budget amount.");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    public void refreshData() {
        if (monthBox == null || tableModel == null) {
            return;
        }

        String month = getSelectedMonth();

        try {
            double income = expenseService.getMonthlyIncome(month);
            double expense = expenseService.getMonthlyExpense(month);
            double balance = income - expense;
            double budget = expenseService.getMonthlyBudget(month);

            incomeLabel.setText(formatMoney(income));
            expenseLabel.setText(formatMoney(expense));
            balanceLabel.setText(formatMoney(balance));
            budgetLabel.setText(formatMoney(budget));

            tableModel.setRowCount(0);

            List<Transaction> transactions =
                expenseService.getMonthlyTransactions(month);

            for (Transaction transaction : transactions) {
                tableModel.addRow(new Object[]{
                    transaction.getId(),
                    transaction.getTransactionType(),
                    formatMoney(transaction.getAmount()),
                    transaction.getCategory(),
                    transaction.getTransactionDate(),
                    transaction.getDescription() == null
                        ? "" : transaction.getDescription()
                });
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private String getSelectedMonth() {
        return (String) monthBox.getSelectedItem();
    }

    private String formatMoney(double amount) {
        return String.format("৳%.2f", amount);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message == null
                ? "An unexpected error occurred."
                : message,
            "LifeSync",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
