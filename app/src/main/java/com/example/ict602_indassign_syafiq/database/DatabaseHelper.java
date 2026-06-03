package com.example.ict602_indassign_syafiq.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.ict602_indassign_syafiq.models.BillModel;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "Electricity_Estimator.db";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_NAME = "billing_records";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_MONTH = "month";
    public static final String COLUMN_UNITS = "usage_kwh";
    public static final String COLUMN_REBATE = "rebate_pct";
    public static final String COLUMN_CHARGES = "total_charges";
    public static final String COLUMN_FINAL = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MONTH + " TEXT NOT NULL, "
                + COLUMN_UNITS + " REAL NOT NULL, "
                + COLUMN_REBATE + " REAL NOT NULL, "
                + COLUMN_CHARGES + " REAL NOT NULL, "
                + COLUMN_FINAL + " REAL NOT NULL" + ")";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public boolean insertBillingRecord(BillModel bill) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_MONTH, bill.getMonth());
        cv.put(COLUMN_UNITS, bill.getUnits());
        cv.put(COLUMN_REBATE, bill.getRebate());
        cv.put(COLUMN_CHARGES, bill.getTotalCharges());
        cv.put(COLUMN_FINAL, bill.getFinalCost());

        long result = db.insert(TABLE_NAME, null, cv);
        db.close();
        return result != -1;
    }

    public List<BillModel> readAllRecords() {
        List<BillModel> outputList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                BillModel model = new BillModel(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getDouble(2),
                        cursor.getDouble(3),
                        cursor.getDouble(4),
                        cursor.getDouble(5)
                );
                outputList.add(model);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return outputList;
    }

    public boolean updateBillingRecord(BillModel bill) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_MONTH, bill.getMonth());
        cv.put(COLUMN_UNITS, bill.getUnits());
        cv.put(COLUMN_REBATE, bill.getRebate());
        cv.put(COLUMN_CHARGES, bill.getTotalCharges());
        cv.put(COLUMN_FINAL, bill.getFinalCost());
        int count = db.update(TABLE_NAME, cv, COLUMN_ID + " = ?", new String[]{String.valueOf(bill.getId())});
        db.close();
        return count > 0;
    }

    public boolean deleteBillingRecord(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int count = db.delete(TABLE_NAME, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return count > 0;
    }
}
