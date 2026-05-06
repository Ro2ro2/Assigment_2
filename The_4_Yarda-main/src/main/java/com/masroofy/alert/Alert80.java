package com.masroofy.alert;

public class Alert80 {

        public void check(double percentage) {
            if (percentage >= 80.0 && percentage < 100.0) {
                triggerNotification();
            }
        }
        private void triggerNotification() {
            System.out.println("[ALERT] Warning: You have used 80% of your allowance.");
        }
    }

