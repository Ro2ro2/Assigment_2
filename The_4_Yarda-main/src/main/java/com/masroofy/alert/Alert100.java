package com.masroofy.alert;

public class Alert100 {

    public void check(double percentage) {
        if (percentage >= 100.0) {
            triggerNotification();
        }
    }

    private void triggerNotification() {

        System.out.println("[ALERT] Budget Exhausted.");
    }
}

