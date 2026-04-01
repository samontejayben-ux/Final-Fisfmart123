package com.example.fishmartapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText itemNameInput, weightInput, pricePerKiloInput;
    private TextView totalPrice, grandTotal;
    private Button addButton, clearButton, clearHistoryButton;
    private ListView historyList;

    private ArrayList<String> history = new ArrayList<>();
    private ArrayAdapter<String> historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        itemNameInput = findViewById(R.id.itemNameInput);
        weightInput = findViewById(R.id.weightInput);
        pricePerKiloInput = findViewById(R.id.pricePerKiloInput);
        totalPrice = findViewById(R.id.totalPrice);
        grandTotal = findViewById(R.id.grandTotal);
        addButton = findViewById(R.id.addButton);
        clearButton = findViewById(R.id.clearButton);
        clearHistoryButton = findViewById(R.id.clearHistoryButton);
        historyList = findViewById(R.id.historyList);

        // Setup history adapter
        historyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, history);
        historyList.setAdapter(historyAdapter);

        // Update total price dynamically
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { updateCurrentTotal(); }
        };

        itemNameInput.addTextChangedListener(watcher);
        weightInput.addTextChangedListener(watcher);
        pricePerKiloInput.addTextChangedListener(watcher);

        // Add item to history
        addButton.setOnClickListener(v -> addItemToHistory());

        // Clear inputs
        clearButton.setOnClickListener(v -> {
            itemNameInput.setText("");
            weightInput.setText("");
            pricePerKiloInput.setText("");
            totalPrice.setText("Total Price: 0");
        });

        // Clear history
        clearHistoryButton.setOnClickListener(v -> {
            history.clear();
            historyAdapter.notifyDataSetChanged();
            grandTotal.setText("Grand Total: 0 PHP");
        });
    }

    private void updateCurrentTotal() {
        String itemName = itemNameInput.getText().toString().trim();
        String weightStr = weightInput.getText().toString().trim();
        String priceStr = pricePerKiloInput.getText().toString().trim();

        if (!itemName.isEmpty() && !weightStr.isEmpty() && !priceStr.isEmpty()) {
            try {
                double weight = Double.parseDouble(weightStr);
                double price = Double.parseDouble(priceStr);
                double total = weight * price;
                totalPrice.setText(itemName + " Total Price: " + total + " PHP");
            } catch (NumberFormatException e) {
                totalPrice.setText("Total Price: 0");
            }
        } else {
            totalPrice.setText("Total Price: 0");
        }
    }

    private void addItemToHistory() {
        String itemName = itemNameInput.getText().toString().trim();
        String weightStr = weightInput.getText().toString().trim();
        String priceStr = pricePerKiloInput.getText().toString().trim();

        if (!itemName.isEmpty() && !weightStr.isEmpty() && !priceStr.isEmpty()) {
            try {
                double weight = Double.parseDouble(weightStr);
                double price = Double.parseDouble(priceStr);
                double total = weight * price;

                String entry = itemName + " → " + weight + "kg × " + price + " PHP = " + total + " PHP";
                history.add(entry);
                historyAdapter.notifyDataSetChanged();

                // Update grand total
                double grand = 0;
                for (String h : history) {
                    String[] parts = h.split("= ");
                    grand += Double.parseDouble(parts[1].replace(" PHP", "").trim());
                }
                grandTotal.setText("Grand Total: " + grand + " PHP");

                // Clear inputs
                itemNameInput.setText("");
                weightInput.setText("");
                pricePerKiloInput.setText("");
                totalPrice.setText("Total Price: 0");

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid input!", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
        }
    }
}