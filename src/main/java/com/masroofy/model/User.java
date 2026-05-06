package com.masroofy.model;

public class User {
    private int id;
    private String name;
    private String pinHash;

    public User(int id, String name, String pinHash) {
        this.id      = id;
        this.name    = name;
        this.pinHash = pinHash;
    }

    public int getId()        { return id; }
    public String getName()   { return name; }
    public String getPinHash(){ return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }
}