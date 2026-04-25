//Κεντρική οθόνη εφαρμογής
package com.example.myapplication4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity; //Λειτουργίες Activity

public class MainActivity extends AppCompatActivity {

    //Μεταβλητές που συνδέονται με τα στοιχεία του XML
    TextView welcome;
    Button addBtn, viewBtn, logoutBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //Μέθοδος όταν ανοίγει το Activity
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); //Συνδέει το αρχείο με το activity_main.xml

        //Συνδέει τις μεταβλητές Java με τα στοιχεία του layout μέσω των id τους
        welcome = findViewById(R.id.txtWelcome);
        addBtn = findViewById(R.id.btnAddExpense);
        viewBtn = findViewById(R.id.btnViewExpenses);
        logoutBtn = findViewById(R.id.btnLogout);

        //Αρχικό κείμενο καλωσορίσματος
        welcome.setText("Welcome to Smart Ledger");

        //Όταν πατηθεί το κουμπί Add Expense , ανοίγει το AddExpenseActivity
        addBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddExpenseActivity.class);
            startActivity(intent);
        });



        //Όταν πατηθεί το κουμπί View Expenses , ανοίγει το ExpenseListActivity
        viewBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ExpenseListActivity.class);
            startActivity(intent);
        });

        //Το Logout Button μας πηγαίνει πίσω στο Login Page
        logoutBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}