package com.masroofy.view;

import com.masroofy.controller.ExpenseController;
import com.masroofy.model.Category;
import com.masroofy.model.Expense;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TransactionHistoryScreen extends JPanel implements ExpenseController.Observer {
    private final ExpenseController expenseController;
    private final MainFrame mainFrame;

    //DefaultTableModel is the data behind the JTable
    private final DefaultTableModel tableModel;
    //JTable is the actual visual table the user sees
    private final JTable table;
    // TableRowSorter filters which rows are visible
    private final TableRowSorter<DefaultTableModel> sorter;
    // Dropdown to filter by category
    private final JComboBox<String> categoryFilter;
    //Field to filter by date
    private final JTextField dateFilter = new JTextField(10);
    //displaying dates
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public TransactionHistoryScreen(ExpenseController expenseController, MainFrame mainFrame) {
        this.expenseController = expenseController;
        this.mainFrame = mainFrame;

        // observer so table refreshes with expenses cahnge
        expenseController.addObserver(this);
        setLayout(new BorderLayout());
        setBackground(new Color(26, 31, 43));

        //title and back button
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(219, 0, 7));
        topPanel.setOpaque(true);

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        backButton.setBackground(new Color(219, 0, 7));
        backButton.setForeground(new Color(245, 245, 245));
        backButton.addActionListener(e -> mainFrame.showScreen("dashboard"));
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel title = new JLabel("Transaction History", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBackground(new Color(219, 0, 7));
        title.setForeground(new Color(245, 245, 245));
        title.setOpaque(true);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        topPanel.add(title, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Filter bar and table
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(26, 31, 43));

        //Filter Bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        filterPanel.setBackground(new Color(26, 31, 43));

        JLabel categoryLabel = new JLabel("Category: ");
        categoryLabel.setForeground(new Color(191, 195, 201));

        JLabel dateLabel = new JLabel("Date (yyyy-mm-dd): ");
        dateLabel.setForeground(new Color(191, 195, 201));

        // Category dropdown
        String[] categoryOptions = new String[Category.values().length + 1];
        categoryOptions[0] = "All Categories";
        for (int i = 0; i < Category.values().length; i++) {
            categoryOptions[i + 1] = Category.values()[i].name();
        }
        categoryFilter = new JComboBox<>(categoryOptions);
        categoryFilter.setBackground(new Color(43, 47, 58));
        categoryFilter.setForeground(new Color(245, 245, 245));
        //when the user selects a category, apply the filter
        categoryFilter.addActionListener(e -> applyFilters());

        dateFilter.setBackground(new Color(43, 47, 58));
        dateFilter.setForeground(new Color(245, 245, 245));
        dateFilter.setCaretColor(new Color(245, 245, 245));
        dateFilter.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)));
        //when the user puts in the date apply the filter
        dateFilter.addActionListener(e -> applyFilters());

        JButton clearBtn = new JButton("Clear Filters");
        clearBtn.setBackground(new Color(43, 47, 58));
        clearBtn.setForeground(new Color(245, 245, 245));
        clearBtn.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)));
        clearBtn.addActionListener(e -> {
            categoryFilter.setSelectedIndex(0);
            dateFilter.setText("");
            applyFilters();
        });

        filterPanel.add(categoryLabel);
        filterPanel.add(categoryFilter);
        filterPanel.add(dateLabel);
        filterPanel.add(dateFilter);
        filterPanel.add(clearBtn);
        centerPanel.add(filterPanel, BorderLayout.NORTH);

        //Table
        String[] columns = {"ID", "Amount (EGP)", "Category", "Date & Time"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.setBackground(new Color(43, 47, 58));
        table.setForeground(new Color(245, 245, 245));
        table.setGridColor(new Color(212, 175, 55));
        table.getTableHeader().setBackground(new Color(219, 0, 7));
        table.getTableHeader().setForeground(new Color(245, 245, 245));
        table.setOpaque(true);
        table.setSelectionBackground(new Color(219, 0, 7));
        table.setSelectionForeground(new Color(245, 245, 245));

        //TableRowSorter is for filtering
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // JScrollPane wraps the table so it gets a scrollbar
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(43, 47, 58));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        //Delete Button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        bottomPanel.setBackground(new Color(26, 31, 43));

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(219, 0, 7));
        deleteBtn.setForeground(new Color(245, 245, 245)); // EDITED: added so text is visible on red background
        deleteBtn.addActionListener(e -> handleDelete());
        bottomPanel.add(deleteBtn);

        add(bottomPanel, BorderLayout.SOUTH);
        refreshData();
    }

    public void refreshData() {
        //cleartable
        tableModel.setRowCount(0);
        List<Expense> expenses = expenseController.loadHistory();

        for (Expense e : expenses) {
            tableModel.addRow(new Object[]{
                    e.getId(),
                    String.format("%.2f", e.getAmount()),
                    e.getCategory().name(),
                    e.getTimestamp().format(formatter)
            });
        }
    }

    private void applyFilters() {
        java.util.List<RowFilter<DefaultTableModel, Object>> filters = new java.util.ArrayList<>();

        //Category filter
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        //filter if the user didn't select all categories
        if (selectedCategory != null && !selectedCategory.equals("All Categories")) {
            // RowFilter.regexFilter filters rows where column 2 matches the text
            // "(?i)" makes it case-insensitive
            filters.add(RowFilter.regexFilter("(?i)" + selectedCategory, 2));
        }

        //Data filter
        String dateText = dateFilter.getText().trim();
        //Only filters if user typed sth
        if (!dateText.isEmpty()) {
            //filter rows where column 3 (date) contains what the user typed
            filters.add(RowFilter.regexFilter("(?i)" + dateText, 3));
        }

        //apply all filters together
        if (filters.isEmpty()) {
            sorter.setRowFilter(null); // no filter, show everything
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    private void handleDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to delete");
            return;
        }

        //Confirm before deleting
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this expense?", "Delete Expense", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        // convertRowIndexToModel converts the visible row index
        // to the actual row index in the data model
        // These can differ when filters are active
        int modelRow = table.convertRowIndexToModel(selectedRow);
        int expenseID = (int) tableModel.getValueAt(modelRow, 0);

        expenseController.deleteExpense(expenseID);
        refreshData();
    }

    @Override
    public void onExpensesChanged() {
        refreshData();
    }
}