package com.masroofy.view;

import com.masroofy.controller.CycleManager;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class InitializationScreen extends JPanel {
    private final CycleManager cycleManager;
    private final MainFrame mainFrame;

    private final JTextField amountField = new JTextField(20);
    private final JTextField startDateField = new JTextField(20);
    private final JTextField endDateField = new JTextField(20);

    public InitializationScreen(CycleManager cycleManager, MainFrame mainFrame) {
        this.cycleManager = cycleManager;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(new Color(26, 31, 43));

        // Title
        JLabel title = new JLabel("Welcome to Masroofy!", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        title.setForeground(new Color(245, 245, 245));
        title.setBackground(new Color(219, 0, 7));
        title.setOpaque(true);
        add(title, BorderLayout.NORTH);

        // input
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        formPanel.setBackground(new Color(26, 31, 43));

        String[] labelTexts = {"Total Amount: ", "Start Date (yyyy-mm-dd): ", "End Date (yyyy-mm-dd): "};
        JTextField[] fields = {amountField, startDateField, endDateField};

        for (int i = 0; i < labelTexts.length; i++) {
            JLabel label = new JLabel(labelTexts[i]);
            label.setForeground(new Color(191, 195, 201));
            styleField(fields[i]);
            formPanel.add(label);
            formPanel.add(fields[i]);
        }

        add(formPanel, BorderLayout.CENTER);

        // Save button
        JButton saveButton = new JButton("Start Cycle");
        saveButton.setFont(new Font("Arial", Font.BOLD, 16));
        saveButton.setBackground(new Color(219, 0, 7));
        saveButton.setForeground(new Color(245, 245, 245));
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.addActionListener(e -> handleSave());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(26, 31, 43));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));
        buttonPanel.add(saveButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void styleField(JTextField field) {
        field.setBackground(new Color(43, 47, 58));
        field.setForeground(new Color(245, 245, 245));
        field.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)));
        field.setCaretColor(new Color(245, 245, 245));
    }

    private void handleSave() {
        String amountText = amountField.getText().trim();
        String startDateText = startDateField.getText().trim();
        String endDateText = endDateField.getText().trim();

        if (amountText.isEmpty() || startDateText.isEmpty() || endDateText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all the fields");
            return;
        }
        try {
            double amount = Double.parseDouble(amountText);
            LocalDate startDate = LocalDate.parse(startDateText);
            LocalDate endDate = LocalDate.parse(endDateText);

            int cycleId = cycleManager.createCycle(amount, startDate, endDate);
            if (cycleId == -1) {
                JOptionPane.showMessageDialog(this, "Please make sure the amount is positive and the end date is after the start date");
                return;
            }
            mainFrame.showScreen("dashboard");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please use numbers for amount and yyyy-mm-dd for dates");
        }
    }
}