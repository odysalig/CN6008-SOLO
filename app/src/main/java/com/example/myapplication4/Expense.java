//Μοντέλο δεδομένων
package com.example.myapplication4;

public class Expense {
    //Δεδομένα ενός εξόδου
    public String id;
    public double amount;
    public String category;
    public String description;

    public String date;

    public Expense() { //Constructorσ
    }

    public Expense(String id, double amount, String category, String description, String date) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
    }

    @Override
    public String toString() { //Μετατροπή αντικειμένου σε string
        return "€" + amount + " | " + category + " | " + description + " | " + date;
    }
}