
package com.example.studentpayment;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StudentPayment.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE students (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "student_id TEXT UNIQUE, " +
                "email TEXT, " +
                "password TEXT)");

        db.execSQL("CREATE TABLE fees (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "student_id TEXT, " +
                "total_fee REAL, " +
                "deposit REAL)");

        db.execSQL("CREATE TABLE payments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "student_id TEXT, " +
                "amount REAL, " +
                "payment_date TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS payments");
        db.execSQL("DROP TABLE IF EXISTS fees");
        db.execSQL("DROP TABLE IF EXISTS students");
        onCreate(db);
    }

    public boolean insertStudent(String name, String studentId,
                                 String email, String password) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("student_id", studentId);
        values.put("email", email);
        values.put("password", password);

        return db.insert("students", null, values) != -1;
    }

    public boolean checkLogin(String studentId, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM students WHERE student_id=? AND password=?",
                new String[]{studentId, password}
        );

        boolean result = cursor.getCount() > 0;
        cursor.close();

        return result;
    }

    public boolean insertFee(String studentId, double totalFee, double deposit) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("student_id", studentId);
        values.put("total_fee", totalFee);
        values.put("deposit", deposit);

        return db.insert("fees", null, values) != -1;
    }

    public boolean insertPayment(String studentId, double amount, String date) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("student_id", studentId);
        values.put("amount", amount);
        values.put("payment_date", date);

        return db.insert("payments", null, values) != -1;
    }
}
