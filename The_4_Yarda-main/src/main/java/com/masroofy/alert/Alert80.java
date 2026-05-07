package com.masroofy.alert;

import javax.swing.*;

public class Alert80 {

        public void check(double percentage) {
            if (percentage >= 80.0 && percentage < 100.0) {
                triggerNotification();
            }
        }
        private void triggerNotification() {
            JOptionPane.showMessageDialog(null,
                    "Warning: You have used 80% of your allowance!",
                    "Budget Alert",
                    JOptionPane.WARNING_MESSAGE);        }
    }