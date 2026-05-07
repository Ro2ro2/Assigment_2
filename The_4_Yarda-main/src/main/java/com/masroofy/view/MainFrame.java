package com.masroofy.view;

import com.masroofy.controller.AuthenticationManager;
import com.masroofy.controller.CycleManager;
import com.masroofy.controller.DynamicRollover;
import com.masroofy.controller.ExpenseController;
import com.masroofy.data.*;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame{

    // Only the top screen is visible
    //final is like const, can never be reassigned
    private final CardLayout cardLayout = new CardLayout();

    // Container holds all screens
    private final JPanel container = new JPanel(cardLayout);
    private DashboardScreen dashScreen;

    // Data Access Objects
    private final UserDAO userDAO = new UserDAO();
    private final CycleDAO cycleDAO  = new CycleDAO();
    private final DailyLimitDAO dailyLimitDAO = new DailyLimitDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();

    // Controllers
    // Login and pin
    private final AuthenticationManager authenticationManager = new AuthenticationManager(userDAO);

    // Creating and managing budget cycles
    private final CycleManager cycleManager = new CycleManager(cycleDAO, dailyLimitDAO, expenseDAO);

    // Adding, editing and deleting expenses
    private final ExpenseController expenseController = new ExpenseController(expenseDAO, cycleDAO, dailyLimitDAO);
    //Dynamic Rollover = recalculating
    private final DynamicRollover dynamicRollover = new DynamicRollover(cycleDAO, dailyLimitDAO, expenseDAO);


    public MainFrame(){
        setTitle("Masroofy");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 720);
        // Put the window in the center
        setLocationRelativeTo(null);
        setResizable(false);

        //Creating the Screens
        InitializationScreen initScreen = new InitializationScreen(cycleManager, this);
        AuthenticationScreen authScreen = new AuthenticationScreen(authenticationManager, userDAO, cycleManager, this);
        dashScreen = new DashboardScreen(expenseController, dynamicRollover, cycleManager, this);
        ExpenseEntryScreen expenseScreen = new ExpenseEntryScreen(expenseController, this);
        TransactionHistoryScreen historyScreen = new TransactionHistoryScreen(expenseController, this);
        StatsScreen statsScreen = new StatsScreen (expenseController, this);

        // Add them to the container
        container.add(initScreen, "init");
        container.add(authScreen, "auth");
        container.add(dashScreen, "dashboard");
        container.add(expenseScreen, "expense");
        container.add(historyScreen, "history");
        container.add(statsScreen, "stats");
        add(container);

        // Which screen to show first
        if(userDAO.getUser() == null){
            showScreen("init");
        }
        else {
            showScreen("auth");
        }
    }
    public void showScreen(String name){
        cardLayout.show(container, name);

        // Every time we switch to dashboard, refresh its data
        // This handles the case after resetting a cycle
        if (name.equals("dashboard")) {
            dashScreen.refreshData();
        }
    }
}