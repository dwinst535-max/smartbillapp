package com.example.smartbillapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;


import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth, spinnerRebate;
    private EditText edtKwh;
    private TextView txtTotal, txtFinal;
    private Button btnCalculate;
    private Button btnAbout;
    private Button btnViewBills;

    DatabaseHelper db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        spinnerRebate = findViewById(R.id.spinnerRebate);
        edtKwh = findViewById(R.id.edtKwh);
        btnCalculate = findViewById(R.id.btnCalculate);
        txtTotal = findViewById(R.id.txtTotal);
        txtFinal = findViewById(R.id.txtFinal);
        btnAbout = findViewById(R.id.btnAbout);
        btnViewBills = findViewById(R.id.btnViewBills);


        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // open AboutActivity
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
        // Listener View Bills
        btnViewBills.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BillListActivity.class);
            startActivity(intent);
        });


        String[] months = {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        };

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerMonth.setAdapter(monthAdapter);

        String[] rebates = {"0", "1", "2", "3", "4", "5"};

        ArrayAdapter<String> rebateAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                rebates
        );
        rebateAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerRebate.setAdapter(rebateAdapter);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String kwhInput = edtKwh.getText().toString();

                if (kwhInput.isEmpty()) {
                    Toast.makeText(
                            MainActivity.this,
                            "Please enter electricity usage (kWh)",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                int kwh = Integer.parseInt(kwhInput);
                double totalCharges = calculateBill(kwh);

                int rebatePercent = Integer.parseInt(
                        spinnerRebate.getSelectedItem().toString()
                );

                double finalCost =
                        totalCharges - (totalCharges * rebatePercent / 100.0);

                txtTotal.setText(
                        "Total Charges: RM " + String.format("%.2f", totalCharges)
                );
                txtFinal.setText(
                        "Final Cost: RM " + String.format("%.2f", finalCost)
                );

                // SAVE DATA TO DATABASE
                String month = spinnerMonth.getSelectedItem().toString();

                boolean inserted = db.insertBill(
                        month,
                        kwh,
                        totalCharges,
                        rebatePercent,
                        finalCost
                );

                if (inserted) {
                    Toast.makeText(
                            MainActivity.this,
                            "Bill saved successfully",
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(
                            MainActivity.this,
                            "Failed to save bill",
                            Toast.LENGTH_SHORT
                    ).show();
                }

            }
        });
    }

    private double calculateBill(int kwh) {
        if (kwh <= 200) {
            return kwh * 0.218;
        } else if (kwh <= 300) {
            return (200 * 0.218) + ((kwh - 200) * 0.334);
        } else if (kwh <= 600) {
            return (200 * 0.218)
                    + (100 * 0.334)
                    + ((kwh - 300) * 0.516);
        } else {
            return (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((kwh - 600) * 0.546);
        }
    }
}
