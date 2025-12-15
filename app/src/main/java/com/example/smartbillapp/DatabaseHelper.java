package com.example.smartbillapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricity.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "bill";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_KWH = "kwh";
    public static final String COL_TOTAL = "total";
    public static final String COL_REBATE = "rebate";
    public static final String COL_FINAL = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_NAME + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_MONTH + " TEXT, " +
                        COL_KWH + " INTEGER, " +
                        COL_TOTAL + " REAL, " +
                        COL_REBATE + " INTEGER, " +
                        COL_FINAL + " REAL)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Insert data
    public boolean insertBill(String month, int kwh, double total, int rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_KWH, kwh);
        values.put(COL_TOTAL, total);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        long result = db.insert(TABLE_NAME, null, values);
        return result != -1;
    }

    // Get all bills
    public Cursor getAllBills() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT id, month, final_cost FROM " + TABLE_NAME,
                null
        );
    }
    // Get all bills as ArrayList for ListView
    public ArrayList<String> getAllBillsList() {
        ArrayList<String> bills = new ArrayList<>();
        Cursor cursor = getAllBills(); // pakai method yang sudah ada

        if (cursor.moveToFirst()) {
            do {
                String month = cursor.getString(cursor.getColumnIndex("month"));
                double finalCost = cursor.getDouble(cursor.getColumnIndex("final_cost"));
                bills.add(month + ": RM " + String.format("%.2f", finalCost));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bills;
    }


    // Get bill by id
    public Cursor getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE id=?",
                new String[]{String.valueOf(id)}
        );
    }

    // Get bill details by month
    public Cursor getBillDetailsByMonth(String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE month=?",
                new String[]{month}
        );
    }

}
