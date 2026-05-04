package com.masroofy.model;

public enum Category {
    FOOD,
    TRANSPORT,
    ENTERTAINMENT,
    OTHER;

    // Converts a DB string back to enum safely
    public static Category fromString(String value) {
        for (Category c : values()) {
            if (c.name().equalsIgnoreCase(value)) return c;
        }
        return OTHER;
    }
}