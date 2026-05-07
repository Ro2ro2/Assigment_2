package com.masroofy.view;

import com.masroofy.controller.AuthenticationManager;
import com.masroofy.controller.CycleManager;
import com.masroofy.data.UserDAO;
import com.masroofy.model.User;

import javax.swing.*;
import java.awt.*;

public class AuthenticationScreen extends JPanel{
    private final AuthenticationManager authenticationManager;
    private final CycleManager cycleManager;
    private final MainFrame mainFrame;

    private final JPasswordField pinField = new JPasswordField(20);
    private final JTextField nameField = new JTextField(20);

    private final boolean isNewUser;

    public AuthenticationScreen(AuthenticationManager authenticationManager, UserDAO userDAO, CycleManager cycleManager, MainFrame mainFrame){
        this.authenticationManager = authenticationManager;
        this.cycleManager = cycleManager;
        this.mainFrame = mainFrame;

        User existingUser = userDAO.getUser();
        this.isNewUser = (existingUser == null);

        setLayout(new BorderLayout());

        // Title
        String titleText = isNewUser ? "Create Your PIN" : "Welcome Back!";
        JLabel title = new JLabel(titleText, SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        //In signup we need 2 rows name and pin
        // In login we need only 1 pin
        int rows = isNewUser ? 2 : 1;
        JPanel formPanel = new JPanel(new GridLayout(rows, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        if (isNewUser){
            formPanel.add(new JLabel("Please enter your Name: "));
            formPanel.add(nameField);
        }

        formPanel.add(new JLabel("Please enter a 4-digit PIN: "));
        formPanel.add(pinField);

        add(formPanel, BorderLayout.CENTER);

        //Button
        String buttonText = isNewUser ? "Create Account" : "Login";
        JButton actionButton = new JButton(buttonText);
        actionButton.setFont(new Font("Arial", Font.BOLD, 16));

        actionButton.addActionListener(e -> handleAction());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));
        buttonPanel.add(actionButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void handleAction() {
        String pin = new String(pinField.getPassword()).trim();

        if (isNewUser) {
            String name = nameField.getText().trim();
            if(name.isEmpty() || pin.isEmpty()){
                JOptionPane.showMessageDialog(this, "Please fill all the fields");
                return;
            }

            boolean successful = authenticationManager.setPin(name, pin);
            if(!successful){
                JOptionPane.showMessageDialog(this, "PIN must be exactly 4 digits.");
                return;
            }

            if (cycleManager.hasActiveCycle()){
                mainFrame.showScreen("dashboard");
            }
            else {
                mainFrame.showScreen("init");
            }
        }
        else {
            if (authenticationManager.isLockedOut()){
                long secondsLeft = authenticationManager.getLockRemainingMs() / 1000;
                JOptionPane.showMessageDialog(this, "Too many Wrong attempts. Try again in " + secondsLeft + " seconds");
                return;
            }

            boolean correct = authenticationManager.verifyPin(pin);
            if(!correct) {
                int attemptsLeft = 3 - authenticationManager.getFailedAttempts();
                JOptionPane.showMessageDialog(this, "Wrong PIN." + attemptsLeft + " attempts left");
                pinField.setText("");
                return;
            }
            mainFrame.showScreen("dashboard");
        }
    }
}
