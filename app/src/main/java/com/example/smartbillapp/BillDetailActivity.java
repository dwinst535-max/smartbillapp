package com.example.smartbillapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class BillDetailActivity extends AppCompatActivity {

    private TextView tvMonth, tvUnit, tvTotal, tvRebate, tvFinalCost;
    private DatabaseHelper db;
    private String month;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        // Initialize TextViews
        tvMonth = findViewById(R.id.tvMonth);
        tvUnit = findViewById(R.id.tvUnit);
        tvTotal = findViewById(R.id.tvTotal);
        tvRebate = findViewById(R.id.tvRebate);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        db = new DatabaseHelper(this);

        // Get month from Intent
        month = getIntent().getStringExtra("month");

        loadBillDetails();
    }

    private void loadBillDetails() {
        // Get bill details from database
        Cursor cursor = db.getBillDetailsByMonth(month);

        if (cursor.moveToFirst()) {

            tvMonth.setText("Month: " +
                    cursor.getString(cursor.getColumnIndex("month")));

            tvUnit.setText("Unit (kWh): " +
                    cursor.getInt(cursor.getColumnIndex("kwh")));

            tvTotal.setText("Total Charges: RM " +
                    String.format("%.2f",
                            cursor.getDouble(cursor.getColumnIndex("total"))));

            tvRebate.setText("Rebate (%): " +
                    cursor.getInt(cursor.getColumnIndex("rebate")));

            tvFinalCost.setText("Final Cost: RM " +
                    String.format("%.2f",
                            cursor.getDouble(cursor.getColumnIndex("final_cost"))));
        }

        cursor.close();
    }
}
