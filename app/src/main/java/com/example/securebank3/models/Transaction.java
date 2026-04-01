package com.example.securebank3.models;

public class Transaction {
    public String id;
    public String type; // e.g., "Debit", "Credit"
    public String title;
    public String amount;
    public String date;
    public String details;

    public Transaction() {
    }

    public Transaction(String id, String type, String title, String amount, String date, String details) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.amount = amount;
        this.date = date;
        this.details = details;
    }
}