package com.masroofy.view;

import com.masroofy.controller.ExpenseController;
import com.masroofy.model.Category;
//field
import javax.swing.*;
import java.awt.*;

public class ExpenseEntryScreen extends JPanel{
    private final ExpenseController expenseController;
    private final MainFrame mainFrame;

    private final JTextField amountField = new JTextField(20);
    private Category selectedCategory = null;
    private final JButton[] categoryButtons = new JButton[Category.values().length];

    public ExpenseEntryScreen(ExpenseController expenseController, MainFrame mainFrame){
        this.expenseController = expenseController;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(new Color(26, 31, 43));

        // Title and back button
        JPanel topPanel = new JPanel(new BorderLayout());

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> mainFrame.showScreen("dashboard"));
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        backButton.setBackground(new Color(219, 0, 7));
        backButton.setForeground(new Color(245, 245, 245));
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel title = new JLabel("Add Expense", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBackground(new Color(219, 0, 7));
        title.setForeground(new Color(245, 245, 245));
        title.setOpaque(true);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        topPanel.add(title, BorderLayout.CENTER);
        topPanel.setBackground(new Color(26, 31, 43));

        add(topPanel, BorderLayout.NORTH);

        // Amount field and category buttons
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        centerPanel.setBackground(new Color(26, 31, 43));

        // Amount Input
        JLabel amountLabel = new JLabel("Amount (EGP):");
        amountLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        amountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountLabel.setForeground(new Color(245, 245, 245));

        amountField.setFont(new Font("Arial", Font.PLAIN, 18));
        amountField.setBackground(new Color(43, 47, 58));
        amountField.setForeground(new Color(245, 245, 245));
        amountField.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)));
        // Limit the field
        amountField.setMaximumSize(new Dimension(300, 40));
        amountField.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(amountLabel);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(amountField);
        centerPanel.add(Box.createVerticalStrut(25)); // Big gap before category

        // Category Label
        JLabel categoryLabel = new JLabel("Select Category: ");
        categoryLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        categoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        categoryLabel.setForeground(new Color(245, 245, 245));

        centerPanel.add(categoryLabel);
        centerPanel.add(Box.createVerticalStrut(10));

        // Category buttons
        JPanel categoryPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        categoryPanel.setBackground(new Color(26, 31, 43));

        // category.values returns all category
        Category[] categories = Category.values();

        for (int i = 0; i < categories.length; i++){
            Category cat = categories[i];

            // Create a button with the category name
            JButton btn = new JButton(cat.name());
            btn.setFont(new Font("Arial", Font.PLAIN, 14));
            btn.setBackground(new Color(43, 47, 58));
            btn.setForeground(new Color(245, 245, 245));
            btn.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)));
            btn.setOpaque(true);

            categoryButtons[i] = btn;
            btn.addActionListener(e -> {
                selectedCategory = cat;
                highlightSelected(btn);
            });
            categoryPanel.add(btn);
        }
        centerPanel.add(categoryPanel);
        add(centerPanel, BorderLayout.CENTER);

        // Save Button
        JButton saveButton = new JButton("Save Expense");
        saveButton.setFont(new Font("Arial", Font.BOLD, 16));
        saveButton.setBackground(new Color(219, 0, 7));
        saveButton.setForeground(new Color(245, 245, 245));

        saveButton.addActionListener(e -> handleSave());

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));
        bottomPanel.setBackground(new Color(26, 31, 43));

        bottomPanel.add(saveButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // highlights the selected category button in blue and resets all other buttons back to default
    private void highlightSelected (JButton selected) {
        for (JButton btn : categoryButtons) {
            if (btn == null) continue;

            if (btn == selected){
                btn.setForeground(new Color(245, 245, 245));
                btn.setBackground(new Color(219, 0, 7));
            }
            else {
                btn.setForeground(null);
                btn.setBackground(null);
            }
        }
    }

    private void handleSave() {
        String amountText = amountField.getText().trim();

        if (amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an amount");
            return;
        }
        if (selectedCategory == null){
            JOptionPane.showMessageDialog(this, "Please select a category");
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);

            boolean success = expenseController.addExpense(amount, selectedCategory);
            if(!success) {
                JOptionPane.showMessageDialog(this, "Could not save expense. Make sure a budget cycle is active");
                return;
            }

            // Clear the fields so the screen is ready for next expense
            amountField.setText("");
            selectedCategory = null;

            // Reset category button color back to default
            for (JButton btn : categoryButtons){
                if (btn != null) {
                    btn.setBackground(null);
                    btn.setForeground(null);
                }
            }

            // Go back to the dashboard
            mainFrame.showScreen("dashboard");
        }
        catch (NumberFormatException ex){
            JOptionPane.showMessageDialog(this, "Invalid amount. Please enter a number");
        }
    }
}