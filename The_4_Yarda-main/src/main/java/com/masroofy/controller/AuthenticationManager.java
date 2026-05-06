package com.masroofy.controller;

import com.masroofy.data.UserDAO;
import com.masroofy.model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthenticationManager {
    private static final int  MAX_ATTEMPTS  = 3;
    private static final long LOCKOUT_MS    = 30_000L;   // 30 seconds
    private final UserDAO userDAO;
    private int  failedAttempts = 0;
    private long lockUntilMs    = 0;
    public AuthenticationManager(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    private boolean isValidPin(String pin) {
        return pin != null && pin.matches("\\d{4}");
    }

    String hashPin(String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(pin.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // Should never happen
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
    public boolean setPin(String name, String pin) {
        if (!isValidPin(pin)) return false;
        String hash = hashPin(pin);
        userDAO.saveUser(new User(1, name, hash));
        return true;
    }

    public boolean isLockedOut() {
        return System.currentTimeMillis() < lockUntilMs;
    }
    public long getLockRemainingMs() {
        return Math.max(0, lockUntilMs - System.currentTimeMillis());
    }

    // calculate attempts
    public int getFailedAttempts() {
        return failedAttempts;
    }
    //check if loged out first
    public boolean verifyPin(String pin) {
        if (isLockedOut()) return false;
        User user = userDAO.getUser();
        if (user == null || user.getPinHash() == null) return false;
        boolean correct = hashPin(pin).equals(user.getPinHash());
        if (correct) {
            failedAttempts = 0;
            return true;
        } else {
            failedAttempts++;
            if (failedAttempts >= MAX_ATTEMPTS) {
                lockUntilMs    = System.currentTimeMillis() + LOCKOUT_MS;
                failedAttempts = 0;                 // should reset counter so next cycle starts fresh
            }
            return false;
        }
    }
}
