package com.masroofy;

import com.masroofy.data.DatabaseHelper;

public class App {

    public static void main(String[] args) {
        DatabaseHelper databaseHelper = DatabaseHelper.getInstance();

        System.out.println("Masroofy database initialized successfully.");

        databaseHelper.closeConnection();
    }
}