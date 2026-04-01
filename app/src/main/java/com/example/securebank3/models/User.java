package com.example.securebank3.models;

public class User {
    public String name;
    public String number;
    public String email;
    public String bank;
    public String username;
    public String upiPinHash;
    public double balance;
    public String cardNumber;

    public User() {
        // Default constructor required for calls to DataSnapshot.getValue(User.class)
    }

    public User(String name, String number, String email, String bank, String username, String upiPinHash) {
        this.name = name;
        this.number = number;
        this.email = email;
        this.bank = bank;
        this.username = username;
        this.upiPinHash = upiPinHash;
        this.balance = 100000.0; // Updated opening balance to ₹1,00,000
        this.cardNumber = "**** **** **** " + (int)(Math.random() * 9000 + 1000);
    }
}