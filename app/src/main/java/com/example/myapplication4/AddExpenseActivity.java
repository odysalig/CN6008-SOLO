//Αρχείο εισαγωγής τιμών
package com.example.myapplication4;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class AddExpenseActivity extends AppCompatActivity {
    //Μεταβλητές πεδίων

    EditText editAmount, editDescription, editDate;
    Spinner spinnerCategory; //Dropdown menu
    Button btnSaveExpense;

    String[] categories = {"Food", "Transport", "Bills", "Shopping", "Other"}; //Πίνακας κατηγοριών

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //Εκτελείται μόλις ανοίξει το αρχείο
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense); //Σύνδεση με το layout activity_add_expense.xml

        //Σύνδεση των στοιχείων του XML με μεταβλητές Java
        editAmount = findViewById(R.id.editAmount);
        editDescription = findViewById(R.id.editDescription);
        editDate = findViewById(R.id.editDate);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSaveExpense = findViewById(R.id.btnSaveExpense);

        //Εμφάνιση κατηγοριών μέσα στο spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        //Εκτελείται όταν ο χρήστης πατήσει το κουμπί Save Expense
        btnSaveExpense.setOnClickListener(v -> {

            //Παίρνει τις τιμές που δώσαμε
            String amountText = editAmount.getText().toString().trim();
            String description = editDescription.getText().toString().trim();
            String date = editDate.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();

           // Έλεγχος αν είναι άδεια
            if (amountText.isEmpty() || description.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Έλεγχος ποσού
            double amount;
            try {
                amount = Double.parseDouble(amountText);
            } catch (Exception e) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }

            // ΕΛΕΓΧΟΣ ΗΜΕΡΟΜΗΝΙΑΣ
            try {
                String[] parts = date.split("/");

                if (parts.length != 3) {
                    Toast.makeText(this, "Use format DD/MM/YYYY", Toast.LENGTH_SHORT).show();
                    return;
                }

                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                int year = Integer.parseInt(parts[2]);

                if (year < 1900) {
                    Toast.makeText(this, "Year must be >= 1900", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (month < 1 || month > 12) {
                    Toast.makeText(this, "Month 1-12", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (day < 1 || day > 31) {
                    Toast.makeText(this, "Day 1-31", Toast.LENGTH_SHORT).show();
                    return;
                }

            } catch (Exception e) {
                Toast.makeText(this, "Invalid date", Toast.LENGTH_SHORT).show();
                return;
            }
            //Δημιουργία νήματος για τη σύνδεση με το internet
            new Thread(() -> {
                try {
                    URL url = new URL(SupabaseClient.URL + "/rest/v1/expenses");

                    //Ανοίγει σύνδεση HTTP και ορίζει μέθοδο POST για αποστολή δεδομένων
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");

                    //Headers που απαιτούνται για πρόσβαση στο supabase rest api
                    conn.setRequestProperty("apikey", SupabaseClient.API_KEY);
                    conn.setRequestProperty("Authorization", "Bearer " + SupabaseClient.API_KEY);
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setRequestProperty("Prefer", "return=representation");

                    conn.setDoOutput(true);

                    //JSON κείμενο με τα δεδομένα για την αποστολή στο backend
                    String json = "{"
                            + "\"amount\": " + amount + ","
                            + "\"category\": \"" + category + "\","
                            + "\"description\": \"" + description + "\","
                            + "\"date\": \"" + date + "\""
                            + "}";

                    OutputStream os = conn.getOutputStream();
                    os.write(json.getBytes());
                    os.flush();
                    os.close();

                    int code = conn.getResponseCode();

                    //Ελέγχει αν η αποθήκευση πετύχει ή βγάλει κάποιο σφάλμα
                    runOnUiThread(() -> {
                        if (code == 201 || code == 200) {
                            Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Error: " + code, Toast.LENGTH_LONG).show();
                        }
                    });

                } catch (Exception e) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Connection error", Toast.LENGTH_LONG).show()
                    );
                }
            }).start();
        });
    }
}