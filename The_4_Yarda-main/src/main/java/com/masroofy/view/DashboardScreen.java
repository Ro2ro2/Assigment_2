package com.masroofy.view;

import com.masroofy.controller.ExpenseController;
import com.masroofy.controller.CycleManager;
import com.masroofy.controller.DynamicRollover;
import com.masroofy.model.AllowanceCycle;
import com.masroofy.model.DailyLimit;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
public class DashboardScreen extends JPanel implements ExpenseController.Observer{
    private final ExpenseController expenseController;
    private final CycleManager cycleManager;
    private final DynamicRollover dynamicRollover;
    private final MainFrame mainFrame;

    private final JLabel balanceLabel = new JLabel("Remaining: --- EGP", SwingConstants.CENTER);
    private final JLabel dailyLabel = new JLabel("Daily Limit: --- EGP", SwingConstants.CENTER);
    private final JLabel cycleInfoLabel = new JLabel("Cycle: ---", SwingConstants.CENTER);

    public DashboardScreen (ExpenseController expenseController, DynamicRollover dynamicRollover, CycleManager cycleManager, MainFrame mainFrame) {
        this.expenseController = expenseController;
        this.cycleManager = cycleManager;
        this.dynamicRollover = dynamicRollover;
        this.mainFrame = mainFrame;

        // Register the dashboard as an observer of the ExpenseController
        // So whenever an expense is added, edit or deleted the screen will update
        expenseController.addObserver(this);
        setLayout(new BorderLayout());
        setBackground(new Color(26, 31, 43));

        // Title
        JLabel title = new JLabel("Masroofy Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(25, 0, 10, 0));
        title.setBackground(new Color(219, 0, 7));
        title.setForeground(new Color(245, 245, 245));
        title.setOpaque(true);
        add(title, BorderLayout.NORTH);

        // Balance info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20,40, 20, 40));
        infoPanel.setOpaque(false);

        //Balance label
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 28));
        balanceLabel.setForeground(new Color(0, 210, 106));
        balanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //Daily Limit
        dailyLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        dailyLabel.setForeground(new Color(245, 245, 245));
        dailyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //Cycle Info
        cycleInfoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        cycleInfoLabel.setForeground(new Color(191, 195, 201));
        cycleInfoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //spacing
        infoPanel.add(Box.createVerticalStrut(20));
        infoPanel.add(balanceLabel);
        infoPanel.add(Box.createVerticalStrut(15));
        infoPanel.add(dailyLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(cycleInfoLabel);

        add(infoPanel, BorderLayout.CENTER);

        // Nav buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 30, 30));
        buttonPanel.setOpaque(false);
        JButton addExpenseBtn = new JButton("+ Add Expense");
        JButton historyBtn = new JButton("Transaction History");
        JButton statsBtn = new JButton("Spending Stats");
        JButton newCycleBtn = new JButton("Reset Cycle");
        // Add Expense
        addExpenseBtn.setFont(new Font("Arial", Font.BOLD, 14));
        addExpenseBtn.setBackground(new Color(219, 0, 7));
        addExpenseBtn.setForeground(new Color (255, 255, 255));

        newCycleBtn.setBackground(new Color(219, 0, 7));
        newCycleBtn.setForeground(new Color (255, 255, 255));

        statsBtn.setBackground(new Color(43, 47, 58));
        statsBtn.setForeground(new Color (245, 245, 245));
        statsBtn.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)));

        historyBtn.setBackground(new Color(43, 47, 58));
        historyBtn.setForeground(new Color (245, 245, 245));
        historyBtn.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)));


        addExpenseBtn.addActionListener(e -> mainFrame.showScreen("expense"));
        historyBtn.addActionListener(e -> mainFrame.showScreen("history"));
        statsBtn.addActionListener(e -> mainFrame.showScreen("stats"));
        newCycleBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to reset your budget cycle?", "Reset Cycle", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION){
                cycleManager.resetCycle();
                mainFrame.showScreen("init");
            }
        });

        buttonPanel.add(addExpenseBtn);
        buttonPanel.add(historyBtn);
        buttonPanel.add(statsBtn);
        buttonPanel.add(newCycleBtn);

        add(buttonPanel, BorderLayout.SOUTH);
        refreshData();
    }

    public void refreshData(){
        AllowanceCycle cycle = cycleManager.getActiveCycle();

        if(cycle == null){
            balanceLabel.setText("Remaining: --- EGP");
            dailyLabel.setText("Daily Limit: --- EGP");
            cycleInfoLabel.setText("No active cycle");
            return;
        }
        double remaining = dynamicRollover.getRemainingBalance(cycle.getId());
        DailyLimit limit = dynamicRollover.loadCurrentLimit(LocalDate.now());
        double dailyLimit = (limit != null) ? limit.getValue() : 0;

        // %.2f formats to 2 decimal places
        balanceLabel.setText(String.format("Remaining: %.2f EGP", remaining));
        dailyLabel.setText(String.format("Daily Limit: %.2f EGP", dailyLimit));
        cycleInfoLabel.setText("Cycle ends: " + cycle.getEndDate());

        double percentLeft = (remaining / cycle.getAmount()) * 100;
        if (percentLeft < 20){
            balanceLabel.setForeground(new Color(219,0,7));
        }
        else {
            balanceLabel.setForeground(new Color(0, 210, 106));
        }
    }

    @Override
    public void onExpensesChanged() {
        refreshData();
    }
}
