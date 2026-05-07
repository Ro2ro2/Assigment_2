package com.masroofy.alert;

import javax.swing.*;

public class Alert100 {

    public void check(double percentage) {
        if (percentage >= 100.0) {
            triggerNotification();
        }
    }

    private void triggerNotification() {
        JOptionPane.showMessageDialog(null,
                "Budget Exhausted! You have used 100% of your allowance.",
                "Budget Alert",
                JOptionPane.ERROR_MESSAGE);
    }
}