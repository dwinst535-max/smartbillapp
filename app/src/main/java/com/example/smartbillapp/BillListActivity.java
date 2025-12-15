package com.example.smartbillapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class BillListActivity extends AppCompatActivity {

    private ListView lvBills;
    private ArrayList<String> billList;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        lvBills = findViewById(R.id.lvBills);
        db = new DatabaseHelper(this);

        loadBills();
    }

    private void loadBills() {
        // Get all bills from database (month + final cost)
        billList = db.getAllBillsList();
        // we will create getAllBills() method in DatabaseHelper

        // Set data to ListView
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );
        lvBills.setAdapter(adapter);

        // When a bill item is clicked, open BillDetailActivity
        lvBills.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // Example item: "January: RM 40.16"
                String selectedItem = billList.get(position);
                String selectedMonth = selectedItem.split(":")[0].trim();


                // Open BillDetailActivity and pass selected month
                Intent intent = new Intent(BillListActivity.this, BillDetailActivity.class);
                intent.putExtra("month", selectedMonth);
                startActivity(intent);
            }
        });
    }
}
