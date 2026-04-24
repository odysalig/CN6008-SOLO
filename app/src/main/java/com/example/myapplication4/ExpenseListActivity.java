//Εμφανίζει τα έξοδα
package com.example.myapplication4;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class ExpenseListActivity extends AppCompatActivity {
    //Μεταβλητές για τη λίστα εξόδων και το συνολικό ποσό

    ListView listViewExpenses;
    TextView txtTotal;

    //Εκτελείται μόλις ανοίξει το αρχείο
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_list);//Συνδέεται με το activity_expense_list.xml

        //Συνδέει τα στοιχεία του XML με μεταβλητές JAVA
        listViewExpenses = findViewById(R.id.listViewExpenses);
        txtTotal = findViewById(R.id.txtTotal);

        //Δημιουργία κουμπιού
        Button btnFutureFeature = findViewById(R.id.btnFutureFeature);

        btnFutureFeature.setOnClickListener(v -> {
            Toast.makeText(this, "Feature coming soon", Toast.LENGTH_SHORT).show();
        });

        //Δημιουργία νήματος για να μη μπλοκάρει το UI κατά το network request
        new Thread(() -> {
            try {
                URL url = new URL(SupabaseClient.URL + "/rest/v1/expenses");

                //Ανοίγει HTTP σύνδεση και ζητάει δεδομένα GET
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("apikey", SupabaseClient.API_KEY);
                conn.setRequestProperty("Authorization", "Bearer " + SupabaseClient.API_KEY);//Καταάλληλα headers για πρόσβαση στο supabase

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );

                //Ενώνει όλες τις γραμμές σε ένα JSON string
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                JSONArray array = new JSONArray(result.toString());

                ArrayList<String> list = new ArrayList<>();
                double total = 0;

                //Επαναλαμβάνεται για κάθε expense που επέστρεψε η βάση
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);

                    //Βασικά παιδία εξόδου
                    double amount = obj.getDouble("amount");
                    String category = obj.getString("category");
                    String description = obj.getString("description");
                    String date = obj.getString("date");

                    total += amount;//Συνολικό άθροισμα

                    list.add("€" + amount + " | " + category + " | " + description + " | " + date);//Μορφωποιημένη γραμμή για εμφάνιση στη λίστα
                }

                double finalTotal = total;

                //Επιστρέφει στο κύριο νήμα για ενημέρωση της διεπαφής
                runOnUiThread(() -> {
                    listViewExpenses.setAdapter(new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            list
                    ));
                    txtTotal.setText("Total: €" + finalTotal);//Εμφανίζει το συνολικό ποσό εξόδων στην οθόνη
                });

                //Έλεγχος σφαλμάτων
            } catch (Exception e) {
                runOnUiThread(() ->
                        txtTotal.setText("Error loading data")
                );
            }
        }).start();
    }
}