package com.example.expensetracker.db;

import static android.content.ContentValues.TAG;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.expensetracker.Model.AuthenModel;
import com.example.expensetracker.Model.ChitieuModel;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.Model.NotificationModel;
import com.example.expensetracker.Model.BudgetModel;
import com.example.expensetracker.Model.CategoryStatModel;
import com.example.expensetracker.Feature.Activity.FilterModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "qlchitieu.db";
    private static final int DATABASE_VERSION = 6;

    public static final String TABLE_USER = "User";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_SDT = "SDT";
    public static final String COLUMN_USER_PASSWORD = "password";

    public static final String TABLE_LOAICHITIEU = "loaichitieu";
    public static final String COLUMN_LCT_ID = "id";
    public static final String COLUMN_LCT_USER_ID = "userID";
    public static final String COLUMN_LCT_TEN = "tenloaichitieu";
    public static final String COLUMN_LCT_MOTA = "motaloaichitieu";

    public static final String TABLE_MUC_CHITIEU = "muc_chitieu";
    public static final String COLUMN_MCT_ID = "id";
    public static final String COLUMN_MCT_USER_ID = "userID";
    public static final String COLUMN_MCT_CHITIEUTHANG_ID = "chitieu_thang_id";
    public static final String COLUMN_MCT_LOAI = "loai";
    public static final String COLUMN_MCT_SOTIEN = "SoTien";
    public static final String COLUMN_MCT_NGAYTAO = "NgayTao";

    public static final String TABLE_EXPENSE_ITEM = "expense_item";
    public static final String COLUMN_EI_ID = "id";
    public static final String COLUMN_EI_USER_ID = "userID";
    public static final String COLUMN_EI_CATEGORY_ID = "category_id";
    public static final String COLUMN_EI_NAME = "name";
    public static final String COLUMN_EI_AMOUNT = "amount";
    public static final String COLUMN_EI_DESCRIPTION = "description";
    public static final String COLUMN_EI_DATE = "date";

    public static final String TABLE_CHITIEU_THANG = "chitieu_thang";
    public static final String COLUMN_CTT_ID = "id";
    public static final String COLUMN_CTT_USER_ID = "userID";
    public static final String COLUMN_CTT_TENCHITIEU = "tenchitieu";
    public static final String COLUMN_CTT_SOTIEN = "sotien";
    public static final String COLUMN_CTT_MOTA = "mota";
    public static final String COLUMN_CTT_NGAYTAO = "ngaytao";
    public static final String COLUMN_CTT_NGAYKETTHUC = "ngayketthuc";

    public static final String TABLE_NOTIFICATION = "notification";
    public static final String COLUMN_NOTIF_ID = "id";
    public static final String COLUMN_NOTIF_USER_ID = "userID";
    public static final String COLUMN_NOTIF_TITLE = "title";
    public static final String COLUMN_NOTIF_MESSAGE = "message";
    public static final String COLUMN_NOTIF_AMOUNT = "amount";
    public static final String COLUMN_NOTIF_REMAINING_BALANCE = "remaining_balance";
    public static final String COLUMN_NOTIF_CATEGORY_NAME = "category_name";
    public static final String COLUMN_NOTIF_DESCRIPTION = "description";
    public static final String COLUMN_NOTIF_DATE = "date";
    public static final String COLUMN_NOTIF_TIMESTAMP = "timestamp";
    public static final String COLUMN_NOTIF_IS_READ = "is_read";

    public static final String TABLE_BUDGET = "budget";
    public static final String COLUMN_BUDGET_ID = "id";
    public static final String COLUMN_BUDGET_USER_ID = "userID";
    public static final String COLUMN_BUDGET_CATEGORY_ID = "category_id";
    public static final String COLUMN_BUDGET_AMOUNT = "budget_amount";
    public static final String COLUMN_BUDGET_PERIOD_TYPE = "period_type";
    public static final String COLUMN_BUDGET_START_DATE = "start_date";
    public static final String COLUMN_BUDGET_END_DATE = "end_date";
    public static final String COLUMN_BUDGET_IS_ACTIVE = "is_active";
    public static final String COLUMN_BUDGET_ALERT_PERCENTAGE = "alert_percentage";
    public static final String COLUMN_BUDGET_CREATED_AT = "created_at";


    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String SQL_CREATE_USER = "CREATE TABLE IF NOT EXISTS " + TABLE_USER + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_NAME + " TEXT NOT NULL, " +
                COLUMN_USER_EMAIL + " TEXT NOT NULL UNIQUE, " +
                COLUMN_USER_SDT + " TEXT, " +
                COLUMN_USER_PASSWORD + " TEXT NOT NULL" +
                ")";
        db.execSQL(SQL_CREATE_USER);

        String SQL_CREATE_LOAICHITIEU = "CREATE TABLE IF NOT EXISTS " + TABLE_LOAICHITIEU + " (" +
                COLUMN_LCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_LCT_USER_ID + " INTEGER, " +
                COLUMN_LCT_TEN + " TEXT NOT NULL UNIQUE, " +
                COLUMN_LCT_MOTA + " TEXT, " +
                "FOREIGN KEY (" + COLUMN_LCT_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COLUMN_USER_ID + ")" +
                ")";
        db.execSQL(SQL_CREATE_LOAICHITIEU);

        String SQL_CREATE_CHITIEU_THANG = "CREATE TABLE IF NOT EXISTS " + TABLE_CHITIEU_THANG + " (" +
                COLUMN_CTT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CTT_USER_ID + " INTEGER, " +
                COLUMN_CTT_TENCHITIEU + " TEXT, " +
                COLUMN_CTT_SOTIEN + " INTEGER, " +
                COLUMN_CTT_MOTA + " TEXT, " +
                COLUMN_CTT_NGAYTAO + " DATE, " +
                COLUMN_CTT_NGAYKETTHUC + " DATE, " +
                "FOREIGN KEY (" + COLUMN_CTT_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COLUMN_USER_ID + ")" +
                ")";
        db.execSQL(SQL_CREATE_CHITIEU_THANG);

        String SQL_CREATE_MUC_CHITIEU = "CREATE TABLE IF NOT EXISTS " + TABLE_MUC_CHITIEU + " (" +
                COLUMN_MCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_MCT_USER_ID + " INTEGER, " +
                COLUMN_MCT_CHITIEUTHANG_ID + " INTEGER, " +
                COLUMN_MCT_LOAI + " TEXT, " +
                COLUMN_MCT_SOTIEN + " INTEGER, " +
                COLUMN_MCT_NGAYTAO + " DATE, " +
                "FOREIGN KEY (" + COLUMN_MCT_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COLUMN_USER_ID + "), " +
                "FOREIGN KEY (" + COLUMN_MCT_CHITIEUTHANG_ID + ") REFERENCES " + TABLE_CHITIEU_THANG + "(" + COLUMN_CTT_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY (" + COLUMN_MCT_LOAI + ") REFERENCES " + TABLE_LOAICHITIEU + "(" + COLUMN_LCT_TEN + ")" +
                ")";
        db.execSQL(SQL_CREATE_MUC_CHITIEU);

        String SQL_CREATE_EXPENSE_ITEM = "CREATE TABLE IF NOT EXISTS " + TABLE_EXPENSE_ITEM + " (" +
                COLUMN_EI_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_EI_USER_ID + " INTEGER, " +
                COLUMN_EI_CATEGORY_ID + " INTEGER, " +
                COLUMN_EI_NAME + " TEXT NOT NULL, " +
                COLUMN_EI_AMOUNT + " INTEGER NOT NULL, " +
                COLUMN_EI_DESCRIPTION + " TEXT, " +
                COLUMN_EI_DATE + " DATE NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_EI_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COLUMN_USER_ID + "), " +
                "FOREIGN KEY (" + COLUMN_EI_CATEGORY_ID + ") REFERENCES " + TABLE_LOAICHITIEU + "(" + COLUMN_LCT_ID + "))"
                ;
        db.execSQL(SQL_CREATE_EXPENSE_ITEM);

        String SQL_CREATE_NOTIFICATION = "CREATE TABLE IF NOT EXISTS " + TABLE_NOTIFICATION + " (" +
                COLUMN_NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NOTIF_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_NOTIF_TITLE + " TEXT NOT NULL, " +
                COLUMN_NOTIF_MESSAGE + " TEXT NOT NULL, " +
                COLUMN_NOTIF_AMOUNT + " INTEGER NOT NULL, " +
                COLUMN_NOTIF_REMAINING_BALANCE + " INTEGER NOT NULL, " +
                COLUMN_NOTIF_CATEGORY_NAME + " TEXT NOT NULL, " +
                COLUMN_NOTIF_DESCRIPTION + " TEXT, " +
                COLUMN_NOTIF_DATE + " TEXT NOT NULL, " +
                COLUMN_NOTIF_TIMESTAMP + " INTEGER NOT NULL, " +
                COLUMN_NOTIF_IS_READ + " INTEGER DEFAULT 0, " +
                "FOREIGN KEY (" + COLUMN_NOTIF_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COLUMN_USER_ID + "))"
                ;
        db.execSQL(SQL_CREATE_NOTIFICATION);

        String SQL_CREATE_BUDGET = "CREATE TABLE IF NOT EXISTS " + TABLE_BUDGET + " (" +
                COLUMN_BUDGET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_BUDGET_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_BUDGET_CATEGORY_ID + " INTEGER, " +
                COLUMN_BUDGET_AMOUNT + " INTEGER NOT NULL, " +
                COLUMN_BUDGET_PERIOD_TYPE + " TEXT NOT NULL, " +
                COLUMN_BUDGET_START_DATE + " DATE NOT NULL, " +
                COLUMN_BUDGET_END_DATE + " DATE, " +
                COLUMN_BUDGET_IS_ACTIVE + " INTEGER DEFAULT 1, " +
                COLUMN_BUDGET_ALERT_PERCENTAGE + " INTEGER DEFAULT 80, " +
                COLUMN_BUDGET_CREATED_AT + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (" + COLUMN_BUDGET_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COLUMN_USER_ID + "), " +
                "FOREIGN KEY (" + COLUMN_BUDGET_CATEGORY_ID + ") REFERENCES " + TABLE_LOAICHITIEU + "(" + COLUMN_LCT_ID + "))"
                ;
        db.execSQL(SQL_CREATE_BUDGET);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 5) {
            String SQL_CREATE_NOTIFICATION = "CREATE TABLE IF NOT EXISTS " + TABLE_NOTIFICATION + " (" +
                    COLUMN_NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NOTIF_USER_ID + " INTEGER NOT NULL, " +
                    COLUMN_NOTIF_TITLE + " TEXT NOT NULL, " +
                    COLUMN_NOTIF_MESSAGE + " TEXT NOT NULL, " +
                    COLUMN_NOTIF_AMOUNT + " INTEGER NOT NULL, " +
                    COLUMN_NOTIF_REMAINING_BALANCE + " INTEGER NOT NULL, " +
                    COLUMN_NOTIF_CATEGORY_NAME + " TEXT NOT NULL, " +
                    COLUMN_NOTIF_DESCRIPTION + " TEXT, " +
                    COLUMN_NOTIF_DATE + " TEXT NOT NULL, " +
                    COLUMN_NOTIF_TIMESTAMP + " INTEGER NOT NULL, " +
                    COLUMN_NOTIF_IS_READ + " INTEGER DEFAULT 0, " +
                    "FOREIGN KEY (" + COLUMN_NOTIF_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COLUMN_USER_ID + "))"
                    ;
            db.execSQL(SQL_CREATE_NOTIFICATION);
        }
        if (oldVersion < 6) {
            String SQL_CREATE_BUDGET = "CREATE TABLE IF NOT EXISTS " + TABLE_BUDGET + " (" +
                    COLUMN_BUDGET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_BUDGET_USER_ID + " INTEGER NOT NULL, " +
                    COLUMN_BUDGET_CATEGORY_ID + " INTEGER, " +
                    COLUMN_BUDGET_AMOUNT + " INTEGER NOT NULL, " +
                    COLUMN_BUDGET_PERIOD_TYPE + " TEXT NOT NULL, " +
                    COLUMN_BUDGET_START_DATE + " DATE NOT NULL, " +
                    COLUMN_BUDGET_END_DATE + " DATE, " +
                    COLUMN_BUDGET_IS_ACTIVE + " INTEGER DEFAULT 1, " +
                    COLUMN_BUDGET_ALERT_PERCENTAGE + " INTEGER DEFAULT 80, " +
                    COLUMN_BUDGET_CREATED_AT + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (" + COLUMN_BUDGET_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COLUMN_USER_ID + "), " +
                    "FOREIGN KEY (" + COLUMN_BUDGET_CATEGORY_ID + ") REFERENCES " + TABLE_LOAICHITIEU + "(" + COLUMN_LCT_ID + "))"
                    ;
            db.execSQL(SQL_CREATE_BUDGET);
        }
        if (oldVersion <= 3) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSE_ITEM);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_MUC_CHITIEU);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHITIEU_THANG);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOAICHITIEU);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
            onCreate(db);
        }
    }

    public long RegisterUser(AuthenModel dataAuthen) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, dataAuthen.getHoTen());
        values.put(COLUMN_USER_EMAIL, dataAuthen.getEmail());
        values.put(COLUMN_USER_PASSWORD, dataAuthen.getPassword());
        long newRowId = db.insert(TABLE_USER, null, values);
        db.close();
        return newRowId;
    }

    public boolean checkEmailUser(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = { COLUMN_USER_EMAIL };
        String selection = COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = { email };
        Cursor cursor = db.query(TABLE_USER, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public boolean checkUser(String email, String passworld) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USER_EMAIL + " = ? AND " + COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {email, passworld};
        Cursor cursor = db.query(TABLE_USER, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_PASSWORD, newPassword);
        String selection = COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = { email };
        int rowsAffected = db.update(TABLE_USER, values, selection, selectionArgs);
        db.close();
        return rowsAffected > 0;
    }

    public AuthenModel getUserInfoByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        AuthenModel user = null;

        String[] columns = { COLUMN_USER_ID, COLUMN_USER_NAME, COLUMN_USER_EMAIL };

        String selection = COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = { email };

        Cursor cursor = db.query(TABLE_USER, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
            String hoTen = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME));

            String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL));

            user = new AuthenModel(id, hoTen, userEmail);
        }
        cursor.close();
        db.close();
        return user;
    }
    public long Taoloaichitieu(LoaichitieuModel dataloaichitieu) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LCT_USER_ID, dataloaichitieu.getUserID());
        values.put(COLUMN_LCT_TEN, dataloaichitieu.getTenloaichitieu());
        values.put(COLUMN_LCT_MOTA, dataloaichitieu.getMotaloaichitieu());
        long newRowId = db.insert(TABLE_LOAICHITIEU, null, values);
        db.close();
        return newRowId;
    }

    public boolean checkLoaiChiTieu(String tenLoaiChiTieu, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_LOAICHITIEU + " WHERE " + COLUMN_LCT_TEN + " = ? AND " + COLUMN_LCT_USER_ID + " = ? COLLATE NOCASE";
        Cursor cursor = db.rawQuery(query, new String[]{tenLoaiChiTieu.trim(), String.valueOf(userId)});
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }
    public ArrayList<LoaichitieuModel> getLoaiChiTieuById(int userId) {
        ArrayList<LoaichitieuModel> loaiChiTieuList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_LOAICHITIEU + " WHERE " + COLUMN_LCT_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LCT_ID));
                String tenLoai = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LCT_TEN));
                String moTa = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LCT_MOTA));
                LoaichitieuModel loaiChiTieu = new LoaichitieuModel(id,userId, tenLoai, moTa);
                loaiChiTieuList.add(loaiChiTieu);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return loaiChiTieuList;
    }
    public LoaichitieuModel getLoaiChiTieuByIdAndUser(int loaiChiTieuId, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] projection = {
                COLUMN_LCT_ID,
                COLUMN_LCT_USER_ID,
                COLUMN_LCT_TEN,
                COLUMN_LCT_MOTA
        };
        String selection = COLUMN_LCT_ID + " = ? AND " + COLUMN_LCT_USER_ID + " = ?";

        String[] selectionArgs = { String.valueOf(loaiChiTieuId), String.valueOf(userId) };
        Cursor cursor = null;
        LoaichitieuModel loaiChiTieu = null;
        try {
            cursor = db.query(TABLE_LOAICHITIEU, projection, selection, selectionArgs, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                loaiChiTieu = new LoaichitieuModel();

                int idCol = cursor.getColumnIndexOrThrow(COLUMN_LCT_ID);
                int userIdCol = cursor.getColumnIndexOrThrow(COLUMN_LCT_USER_ID);
                int tenCol = cursor.getColumnIndexOrThrow(COLUMN_LCT_TEN);
                int moTaCol = cursor.getColumnIndexOrThrow(COLUMN_LCT_MOTA);

                loaiChiTieu.setId(cursor.getInt(idCol));
                loaiChiTieu.setUserID(cursor.getInt(userIdCol));
                loaiChiTieu.setTenloaichitieu(cursor.getString(tenCol));
                loaiChiTieu.setMotaloaichitieu(cursor.getString(moTaCol));
            }
        } catch (Exception e) {
            Log.e("DBHelper_getLoaiChiTieu", "Lỗi: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return loaiChiTieu;
    }

    public boolean updateLoaiChiTieu(LoaichitieuModel loaiChiTieu) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LCT_TEN, loaiChiTieu.getTenloaichitieu());
        values.put(COLUMN_LCT_MOTA, loaiChiTieu.getMotaloaichitieu());

        int rowsAffected = db.update(TABLE_LOAICHITIEU, values,
                COLUMN_LCT_ID + " = ?",
                new String[]{String.valueOf(loaiChiTieu.getId())});

        db.close();
        return rowsAffected > 0;
    }
    public boolean deleteLoaiChiTieu(LoaichitieuModel loaiChiTieu) {
        SQLiteDatabase db = this.getWritableDatabase();

        int rowsDeleted = db.delete(TABLE_LOAICHITIEU,
                COLUMN_LCT_ID + " = ?",
                new String[]{String.valueOf(loaiChiTieu.getId())});

        db.close();
        return rowsDeleted > 0;
    }
    public long Taochitieu(ChitieuModel datachitieuthang) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CTT_USER_ID, datachitieuthang.getUserID());
        values.put(COLUMN_CTT_SOTIEN, datachitieuthang.getSotien());
        values.put(COLUMN_CTT_MOTA, datachitieuthang.getMota());
        values.put(COLUMN_CTT_NGAYTAO, datachitieuthang.getNgaytao());
        values.put(COLUMN_CTT_NGAYKETTHUC, datachitieuthang.getNgayketthuc());
        values.put(COLUMN_CTT_TENCHITIEU, datachitieuthang.getTenchitieu());
        long newRowId = db.insert(TABLE_CHITIEU_THANG, null, values);
        db.close();
        return newRowId;
    }

    public boolean checkTenChiTieu(String tenChiTieu, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_CHITIEU_THANG +
                " WHERE " + COLUMN_CTT_TENCHITIEU + " = ? AND " +
                COLUMN_CTT_USER_ID + " = ? COLLATE NOCASE";
        Cursor cursor = db.rawQuery(query, new String[]{ tenChiTieu.trim(), String.valueOf(userId) });
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public ArrayList<ChitieuModel> getAllChiTieu(String userId) {
        ArrayList<ChitieuModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CHITIEU_THANG +
                " WHERE " + COLUMN_CTT_USER_ID + " = ?", new String[]{userId});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CTT_ID));
                int UserID = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CTT_USER_ID));
                long soTien = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CTT_SOTIEN));
                String moTa = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CTT_MOTA));
                String ngayTao = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CTT_NGAYTAO));
                String ngayKetThuc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CTT_NGAYKETTHUC));
                String tenChiTieu = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CTT_TENCHITIEU));
                ChitieuModel model = new ChitieuModel(id, UserID, null, tenChiTieu, soTien, moTa, ngayTao, ngayKetThuc);
                list.add(model);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public long getTotalIncomeFromBudgets(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SUM(" + COLUMN_CTT_SOTIEN + ") as total FROM " + TABLE_CHITIEU_THANG +
                " WHERE " + COLUMN_CTT_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        
        long total = 0;
        if (cursor.moveToFirst()) {
            int totalIndex = cursor.getColumnIndex("total");
            if (!cursor.isNull(totalIndex)) {
                total = cursor.getLong(totalIndex);
            }
        }
        
        cursor.close();
        db.close();
        return total;
    }

    public ChitieuModel getChiTieuById(int cttId, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] projection = {
                COLUMN_CTT_ID, COLUMN_CTT_USER_ID, COLUMN_CTT_TENCHITIEU, COLUMN_CTT_SOTIEN,
                COLUMN_CTT_MOTA, COLUMN_CTT_NGAYTAO, COLUMN_CTT_NGAYKETTHUC
        };
        String selection = COLUMN_CTT_ID + " = ? AND " + COLUMN_CTT_USER_ID + " = ?";
        String[] selectionArgs = { String.valueOf(cttId), String.valueOf(userId) };
        Cursor cursor = null;
        ChitieuModel chiTieu = null;
        try {
            cursor = db.query(TABLE_CHITIEU_THANG, projection, selection, selectionArgs, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                chiTieu = new ChitieuModel();
                int idCol = cursor.getColumnIndexOrThrow(COLUMN_CTT_ID);
                int userIdCol = cursor.getColumnIndexOrThrow(COLUMN_CTT_USER_ID);
                int tenCol = cursor.getColumnIndexOrThrow(COLUMN_CTT_TENCHITIEU);
                int tienCol = cursor.getColumnIndexOrThrow(COLUMN_CTT_SOTIEN);
                int moTaCol = cursor.getColumnIndexOrThrow(COLUMN_CTT_MOTA);
                int ngayTaoCol = cursor.getColumnIndexOrThrow(COLUMN_CTT_NGAYTAO);
                int ngayKTCol = cursor.getColumnIndexOrThrow(COLUMN_CTT_NGAYKETTHUC);
                chiTieu.setid(cursor.getInt(idCol));
                chiTieu.setUserID(cursor.getInt(userIdCol));
                chiTieu.setTenchitieu(cursor.getString(tenCol));
                chiTieu.setMota(cursor.getString(moTaCol));
                chiTieu.setNgaytao(cursor.getString(ngayTaoCol));
                chiTieu.setNgayketthuc(cursor.getString(ngayKTCol));
                chiTieu.setSotien(cursor.getInt(tienCol));
            }
        } catch (Exception e) {
            Log.e("DBHelper_getChiTieuById", "Lỗi: " + e.getMessage());
        } finally {
            if (cursor != null) { cursor.close(); }
            db.close();
        }
        return chiTieu;
    }

    public boolean updateChiTieu(ChitieuModel chitieuCanSua) {
        if (chitieuCanSua == null || chitieuCanSua.getId() <= 0) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        boolean result = false;

        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_CTT_TENCHITIEU, chitieuCanSua.getTenchitieu());
            values.put(COLUMN_CTT_SOTIEN, chitieuCanSua.getSotien());
            values.put(COLUMN_CTT_MOTA, chitieuCanSua.getMota());
            values.put(COLUMN_CTT_NGAYTAO, chitieuCanSua.getNgaytao());
            values.put(COLUMN_CTT_NGAYKETTHUC, chitieuCanSua.getNgayketthuc());

            String selection = COLUMN_CTT_ID + " = ? AND " + COLUMN_CTT_USER_ID + " = ?";
            String[] selectionArgs = {
                    String.valueOf(chitieuCanSua.getId()),
                    String.valueOf(chitieuCanSua.getUserID())
            };

            int rowsAffected = db.update(TABLE_CHITIEU_THANG, values, selection, selectionArgs);
            result = rowsAffected > 0;

        } catch (Exception e) {
            Log.e("UPDATE_CHITIEU", "Lỗi trong quá trình update: ", e);
        } finally {
            db.close();
        }

        return result;
    }
    public boolean deleteChiTieu(ChitieuModel chitieuCanXoa) {
        if (chitieuCanXoa == null || chitieuCanXoa.getId() <= 0 || chitieuCanXoa.getUserID() <= 0) {
            Log.e("DELETE_CHITIEU", "Đối tượng chi tiêu không hợp lệ hoặc thiếu ID/UserID.");
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        boolean result = false;

        try {
            String selection = COLUMN_CTT_ID + " = ? AND " + COLUMN_CTT_USER_ID + " = ?";
            String[] selectionArgs = {
                    String.valueOf(chitieuCanXoa.getId()),
                    String.valueOf(chitieuCanXoa.getUserID())
            };
            int rowsAffected = db.delete(TABLE_CHITIEU_THANG, selection, selectionArgs);
            result = rowsAffected > 0;
        } catch (Exception e) {
            Log.e("DELETE_CHITIEU", "Lỗi trong quá trình delete: ", e);
        } finally {
            db.close();
        }

        return result;
    }
    public boolean addExpenseItem(int userId, int categoryId, String name, long amount, String description, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EI_USER_ID, userId);
        values.put(COLUMN_EI_CATEGORY_ID, categoryId);
        values.put(COLUMN_EI_NAME, name);
        values.put(COLUMN_EI_AMOUNT, amount);
        values.put(COLUMN_EI_DESCRIPTION, description);
        values.put(COLUMN_EI_DATE, date);

        long result = db.insert(TABLE_EXPENSE_ITEM, null, values);
        db.close();
        return result != -1;
    }
    public boolean updateExpenseItem(int expenseItemId, int userId, int categoryId, String name, long amount, String description, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EI_CATEGORY_ID, categoryId);
        values.put(COLUMN_EI_NAME, name);
        values.put(COLUMN_EI_AMOUNT, amount);
        values.put(COLUMN_EI_DESCRIPTION, description);
        values.put(COLUMN_EI_DATE, date);

        String selection = COLUMN_EI_ID + " = ? AND " + COLUMN_EI_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(expenseItemId), String.valueOf(userId)};

        int rowsAffected = db.update(TABLE_EXPENSE_ITEM, values, selection, selectionArgs);
        db.close();
        return rowsAffected > 0;
    }
    public boolean deleteExpenseItem(int expenseItemId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = COLUMN_EI_ID + " = ? AND " + COLUMN_EI_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(expenseItemId), String.valueOf(userId)};

        int rowsAffected = db.delete(TABLE_EXPENSE_ITEM, selection, selectionArgs);
        db.close();
        return rowsAffected > 0;
    }
    public ArrayList<ExpenseItemModel> getAllExpenseItems(int userId) {
        ArrayList<ExpenseItemModel> expenseItems = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT e.*, l." + COLUMN_LCT_TEN + " as category_name " +
                "FROM " + TABLE_EXPENSE_ITEM + " e " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON e." + COLUMN_EI_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE e." + COLUMN_EI_USER_ID + " = ? " +
                "ORDER BY e." + COLUMN_EI_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                ExpenseItemModel expenseItem = new ExpenseItemModel();
                expenseItem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_ID)));
                expenseItem.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_USER_ID)));
                expenseItem.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_CATEGORY_ID)));
                expenseItem.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
                expenseItem.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_NAME)));
                expenseItem.setAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EI_AMOUNT)));
                expenseItem.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DESCRIPTION)));
                expenseItem.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DATE)));

                expenseItems.add(expenseItem);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return expenseItems;
    }
    public ExpenseItemModel getExpenseItemById(int expenseItemId, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        ExpenseItemModel expenseItem = null;

        String query = "SELECT e.*, l." + COLUMN_LCT_TEN + " as category_name " +
                "FROM " + TABLE_EXPENSE_ITEM + " e " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON e." + COLUMN_EI_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE e." + COLUMN_EI_ID + " = ? AND e." + COLUMN_EI_USER_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(expenseItemId), String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            expenseItem = new ExpenseItemModel();
            expenseItem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_ID)));
            expenseItem.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_USER_ID)));
            expenseItem.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_CATEGORY_ID)));
            expenseItem.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
            expenseItem.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_NAME)));
            expenseItem.setAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EI_AMOUNT)));
            expenseItem.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DESCRIPTION)));
            expenseItem.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DATE)));
        }

        cursor.close();
        db.close();
        return expenseItem;
    }

    public Cursor getAllDataFromTable(int UserID) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] selectionArgs = { String.valueOf(UserID) };
        return db.rawQuery("SELECT * FROM " + TABLE_CHITIEU_THANG + " WHERE " + COLUMN_CTT_USER_ID + " = ?", selectionArgs);
    }


    public void deleteUserData(long userId) {
        Log.d(TAG, "DeleteUserData called for userId: " + userId);
        
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            String[] whereArgs = { String.valueOf(userId) };

            // Xóa theo thứ tự: chi tiêu → danh mục chi tiêu
            // 1. Xóa chi tiêu (expense items) - phụ thuộc vào danh mục
            int deleted1 = db.delete(TABLE_EXPENSE_ITEM, COLUMN_EI_USER_ID + " = ?", whereArgs);
            // 2. Xóa mức chi tiêu - phụ thuộc vào danh mục
            int deleted2 = db.delete(TABLE_MUC_CHITIEU, COLUMN_MCT_USER_ID + " = ?", whereArgs);
            // 3. Xóa ngân sách - phụ thuộc vào danh mục
            int deleted3 = db.delete(TABLE_BUDGET, COLUMN_BUDGET_USER_ID + " = ?", whereArgs);
            // 4. Xóa chi tiêu tháng - phụ thuộc vào user
            int deleted4 = db.delete(TABLE_CHITIEU_THANG, COLUMN_CTT_USER_ID + " = ?", whereArgs);
            // 5. Xóa thông báo - phụ thuộc vào user
            int deleted5 = db.delete(TABLE_NOTIFICATION, COLUMN_NOTIF_USER_ID + " = ?", whereArgs);
            // 6. Cuối cùng xóa danh mục chi tiêu
            int deleted6 = db.delete(TABLE_LOAICHITIEU, COLUMN_LCT_USER_ID + " = ?", whereArgs);

            Log.d(TAG, "Deleted for userId " + userId + ": ExpenseItem=" + deleted1 + 
                      ", MucChiTieu=" + deleted2 + ", Budget=" + deleted3 + 
                      ", ChiTieuThang=" + deleted4 + ", Notification=" + deleted5 + 
                      ", LoaiChiTieu=" + deleted6);

            db.setTransactionSuccessful();
        } catch (SQLException e) {
            Log.e(TAG, "Error deleting user data", e);
            e.printStackTrace();
        } finally {
            db.endTransaction();
            db.close();
        }
    }
    public void deleteUserAccount(long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            String[] whereArgs = { String.valueOf(userId) };

            // Xóa theo thứ tự: chi tiêu → danh mục chi tiêu → user
            // 1. Xóa chi tiêu (expense items) - phụ thuộc vào danh mục
            db.delete(TABLE_EXPENSE_ITEM, COLUMN_EI_USER_ID + " = ?", whereArgs);
            // 2. Xóa mức chi tiêu - phụ thuộc vào danh mục
            db.delete(TABLE_MUC_CHITIEU, COLUMN_MCT_USER_ID + " = ?", whereArgs);
            // 3. Xóa ngân sách - phụ thuộc vào danh mục
            db.delete(TABLE_BUDGET, COLUMN_BUDGET_USER_ID + " = ?", whereArgs);
            // 4. Xóa chi tiêu tháng - phụ thuộc vào user
            db.delete(TABLE_CHITIEU_THANG, COLUMN_CTT_USER_ID + " = ?", whereArgs);
            // 5. Xóa thông báo - phụ thuộc vào user
            db.delete(TABLE_NOTIFICATION, COLUMN_NOTIF_USER_ID + " = ?", whereArgs);
            // 6. Xóa danh mục chi tiêu - phụ thuộc vào user
            db.delete(TABLE_LOAICHITIEU, COLUMN_LCT_USER_ID + " = ?", whereArgs);
            // 7. Cuối cùng xóa user
            db.delete(TABLE_USER, COLUMN_USER_ID + " = ?", new String[]{ String.valueOf(userId) });

            db.setTransactionSuccessful();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public int generateSampleExpenseData(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int count = 0;
        
        String[] categoryNames = {
            "Ăn uống", "Đi lại", "Giải trí", "Mua sắm", 
            "Sức khỏe", "Giáo dục", "Hóa đơn", "Khác"
        };
        
        String[][] sampleExpenses = {
            {"Cơm trưa", "150000", "Ăn trưa tại nhà hàng"},
            {"Cà phê sáng", "35000", "Cà phê tại quán"},
            {"Bữa tối", "200000", "Đi ăn với bạn"},
            {"Đồ uống", "50000", "Nước ngọt, trà sữa"},
            {"Xăng xe", "300000", "Đổ xăng"},
            {"Grab", "85000", "Đi taxi"},
            {"Xe bus", "30000", "Tiền xe bus"},
            {"Xem phim", "200000", "Vé xem phim"},
            {"Karaoke", "500000", "Đi hát karaoke"},
            {"Game", "100000", "Chơi game online"},
            {"Quần áo", "500000", "Mua quần áo mới"},
            {"Đồ dùng", "250000", "Mua đồ dùng gia đình"},
            {"Thuốc", "150000", "Mua thuốc"},
            {"Khám bệnh", "300000", "Khám bệnh tại bệnh viện"},
            {"Sách", "200000", "Mua sách học"},
            {"Học phí", "5000000", "Đóng học phí"},
            {"Điện", "500000", "Tiền điện"},
            {"Nước", "150000", "Tiền nước"},
            {"Internet", "200000", "Tiền internet"},
            {"Chi tiêu khác", "100000", "Chi tiêu không phân loại"}
        };
        
        int[] categoryIndices = {
            0, 0, 0, 0,
            1, 1, 1,
            2, 2, 2,
            3, 3,
            4, 4,
            5, 5,
            6, 6, 6,
            7
        };
        
        ArrayList<Integer> categoryIds = new ArrayList<>();
        for (String categoryName : categoryNames) {
            ArrayList<LoaichitieuModel> existing = getLoaiChiTieuById(userId);
            boolean exists = false;
            int catId = -1;
            
            for (LoaichitieuModel cat : existing) {
                if (cat.getTenloaichitieu().equalsIgnoreCase(categoryName)) {
                    exists = true;
                    catId = cat.getId();
                    break;
                }
            }
            
            if (!exists) {
                LoaichitieuModel newCategory = new LoaichitieuModel(userId, categoryName, "Danh mục " + categoryName);
                long result = Taoloaichitieu(newCategory);
                if (result > 0) {
                    ArrayList<LoaichitieuModel> updated = getLoaiChiTieuById(userId);
                    for (LoaichitieuModel cat : updated) {
                        if (cat.getTenloaichitieu().equalsIgnoreCase(categoryName)) {
                            catId = cat.getId();
                            break;
                        }
                    }
                }
            }
            
            if (catId > 0) {
                categoryIds.add(catId);
            }
        }
        
        if (categoryIds.isEmpty()) {
            LoaichitieuModel defaultCat = new LoaichitieuModel(userId, "Chi tiêu", "Chi tiêu chung");
            long result = Taoloaichitieu(defaultCat);
            if (result > 0) {
                ArrayList<LoaichitieuModel> updated = getLoaiChiTieuById(userId);
                if (!updated.isEmpty()) {
                    categoryIds.add(updated.get(0).getId());
                }
            }
        }
        
        if (categoryIds.isEmpty()) {
            db.close();
            return 0;
        }
        
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        java.util.Random random = new java.util.Random();
        
        // Get total income
        long totalIncome = getTotalIncomeFromBudgets(userId);
        
        for (int day = 0; day < 15; day++) {
            Calendar dayCalendar = (Calendar) calendar.clone();
            dayCalendar.add(Calendar.DAY_OF_MONTH, -day);
            String dateStr = dateFormat.format(dayCalendar.getTime());
            
            int expensesPerDay = random.nextInt(3) + 1;
            
            for (int i = 0; i < expensesPerDay; i++) {
                int expenseIndex = random.nextInt(sampleExpenses.length);
                
                if (expenseIndex < sampleExpenses.length && expenseIndex < categoryIndices.length) {
                    int catIndex = categoryIndices[expenseIndex];
                    if (catIndex < categoryIds.size()) {
                        int categoryId = categoryIds.get(catIndex);
                        String categoryName = categoryNames[catIndex];
                        String name = sampleExpenses[expenseIndex][0];
                        long amount = Long.parseLong(sampleExpenses[expenseIndex][1]);
                        String description = sampleExpenses[expenseIndex][2];
                        
                        long variation = (long)(amount * 0.2 * (random.nextDouble() * 2 - 1));
                        amount = Math.max(10000, amount + variation);
                        
                        boolean success = addExpenseItem(userId, categoryId, name, amount, description, dateStr);
                        if (success) {
                            count++;
                            
                            // Create notification for this expense
                            ArrayList<ExpenseItemModel> allItems = getAllExpenseItems(userId);
                            long totalExpenses = 0;
                            for (ExpenseItemModel item : allItems) {
                                totalExpenses += item.getAmount();
                            }
                            long remainingBalance = totalIncome - totalExpenses;
                            
                            NotificationModel notification = new NotificationModel(
                                userId,
                                "Giao dịch chi tiêu mới",
                                "Đã trừ " + formatCurrency(amount),
                                amount,
                                remainingBalance,
                                categoryName,
                                description,
                                dateStr
                            );
                            
                            addNotification(notification);
                        }
                    }
                }
            }
        }
        
        db.close();
        return count;
    }
    
    private String formatCurrency(long amount) {
        java.text.NumberFormat numberFormat = java.text.NumberFormat.getNumberInstance(Locale.getDefault());
        return numberFormat.format(amount) + " VND";
    }

    public long addNotification(NotificationModel notification) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTIF_USER_ID, notification.getUserId());
        values.put(COLUMN_NOTIF_TITLE, notification.getTitle());
        values.put(COLUMN_NOTIF_MESSAGE, notification.getMessage());
        values.put(COLUMN_NOTIF_AMOUNT, notification.getAmount());
        values.put(COLUMN_NOTIF_REMAINING_BALANCE, notification.getRemainingBalance());
        values.put(COLUMN_NOTIF_CATEGORY_NAME, notification.getCategoryName());
        values.put(COLUMN_NOTIF_DESCRIPTION, notification.getDescription());
        values.put(COLUMN_NOTIF_DATE, notification.getDate());
        values.put(COLUMN_NOTIF_TIMESTAMP, notification.getTimestamp());
        values.put(COLUMN_NOTIF_IS_READ, notification.isRead() ? 1 : 0);

        long result = db.insert(TABLE_NOTIFICATION, null, values);
        db.close();
        return result;
    }

    public ArrayList<NotificationModel> getAllNotifications(int userId) {
        ArrayList<NotificationModel> notifications = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_NOTIFICATION +
                " WHERE " + COLUMN_NOTIF_USER_ID + " = ? " +
                "ORDER BY " + COLUMN_NOTIF_TIMESTAMP + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                NotificationModel notification = new NotificationModel();
                notification.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_ID)));
                notification.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_USER_ID)));
                notification.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TITLE)));
                notification.setMessage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_MESSAGE)));
                notification.setAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_AMOUNT)));
                notification.setRemainingBalance(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_REMAINING_BALANCE)));
                notification.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_CATEGORY_NAME)));
                notification.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_DESCRIPTION)));
                notification.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_DATE)));
                notification.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TIMESTAMP)));
                notification.setRead(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_IS_READ)) == 1);

                notifications.add(notification);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return notifications;
    }

    public int getUnreadNotificationCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_NOTIFICATION +
                " WHERE " + COLUMN_NOTIF_USER_ID + " = ? AND " + COLUMN_NOTIF_IS_READ + " = 0";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return count;
    }

    public boolean markNotificationAsRead(int notificationId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTIF_IS_READ, 1);

        String selection = COLUMN_NOTIF_ID + " = ? AND " + COLUMN_NOTIF_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(notificationId), String.valueOf(userId)};

        int rowsAffected = db.update(TABLE_NOTIFICATION, values, selection, selectionArgs);
        db.close();
        return rowsAffected > 0;
    }

    public boolean markAllNotificationsAsRead(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTIF_IS_READ, 1);

        String selection = COLUMN_NOTIF_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        int rowsAffected = db.update(TABLE_NOTIFICATION, values, selection, selectionArgs);
        db.close();
        return rowsAffected > 0;
    }

    public boolean deleteNotification(int notificationId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = COLUMN_NOTIF_ID + " = ? AND " + COLUMN_NOTIF_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(notificationId), String.valueOf(userId)};

        int rowsAffected = db.delete(TABLE_NOTIFICATION, selection, selectionArgs);
        db.close();
        return rowsAffected > 0;
    }

    // ========== BUDGET METHODS ==========

    public long insertBudget(BudgetModel budget) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BUDGET_USER_ID, budget.getUserId());
        if (budget.getCategoryId() != null) {
            values.put(COLUMN_BUDGET_CATEGORY_ID, budget.getCategoryId());
        } else {
            values.putNull(COLUMN_BUDGET_CATEGORY_ID);
        }
        values.put(COLUMN_BUDGET_AMOUNT, budget.getBudgetAmount());
        values.put(COLUMN_BUDGET_PERIOD_TYPE, budget.getPeriodType());
        values.put(COLUMN_BUDGET_START_DATE, budget.getStartDate());
        if (budget.getEndDate() != null) {
            values.put(COLUMN_BUDGET_END_DATE, budget.getEndDate());
        }
        values.put(COLUMN_BUDGET_IS_ACTIVE, budget.isActive() ? 1 : 0);
        values.put(COLUMN_BUDGET_ALERT_PERCENTAGE, budget.getAlertPercentage());

        long newRowId = db.insert(TABLE_BUDGET, null, values);
        db.close();
        return newRowId;
    }

    public boolean updateBudget(BudgetModel budget) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (budget.getCategoryId() != null) {
            values.put(COLUMN_BUDGET_CATEGORY_ID, budget.getCategoryId());
        } else {
            values.putNull(COLUMN_BUDGET_CATEGORY_ID);
        }
        values.put(COLUMN_BUDGET_AMOUNT, budget.getBudgetAmount());
        values.put(COLUMN_BUDGET_PERIOD_TYPE, budget.getPeriodType());
        values.put(COLUMN_BUDGET_START_DATE, budget.getStartDate());
        if (budget.getEndDate() != null) {
            values.put(COLUMN_BUDGET_END_DATE, budget.getEndDate());
        } else {
            values.putNull(COLUMN_BUDGET_END_DATE);
        }
        values.put(COLUMN_BUDGET_IS_ACTIVE, budget.isActive() ? 1 : 0);
        values.put(COLUMN_BUDGET_ALERT_PERCENTAGE, budget.getAlertPercentage());

        String selection = COLUMN_BUDGET_ID + " = ? AND " + COLUMN_BUDGET_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(budget.getId()), String.valueOf(budget.getUserId())};

        int rowsAffected = db.update(TABLE_BUDGET, values, selection, selectionArgs);
        db.close();
        return rowsAffected > 0;
    }

    public boolean deleteBudget(int budgetId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = COLUMN_BUDGET_ID + " = ? AND " + COLUMN_BUDGET_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(budgetId), String.valueOf(userId)};

        int rowsAffected = db.delete(TABLE_BUDGET, selection, selectionArgs);
        db.close();
        return rowsAffected > 0;
    }

    public ArrayList<BudgetModel> getAllBudgets(int userId) {
        ArrayList<BudgetModel> budgets = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT b.*, l." + COLUMN_LCT_TEN + " as category_name " +
                "FROM " + TABLE_BUDGET + " b " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON b." + COLUMN_BUDGET_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE b." + COLUMN_BUDGET_USER_ID + " = ? " +
                "ORDER BY b." + COLUMN_BUDGET_CREATED_AT + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                BudgetModel budget = new BudgetModel();
                budget.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_ID)));
                budget.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_USER_ID)));
                int categoryIdIndex = cursor.getColumnIndex(COLUMN_BUDGET_CATEGORY_ID);
                if (!cursor.isNull(categoryIdIndex)) {
                    budget.setCategoryId(cursor.getInt(categoryIdIndex));
                }
                budget.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
                budget.setBudgetAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_AMOUNT)));
                budget.setPeriodType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_PERIOD_TYPE)));
                budget.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_START_DATE)));
                int endDateIndex = cursor.getColumnIndex(COLUMN_BUDGET_END_DATE);
                if (!cursor.isNull(endDateIndex)) {
                    budget.setEndDate(cursor.getString(endDateIndex));
                }
                budget.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_IS_ACTIVE)) == 1);
                budget.setAlertPercentage(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_ALERT_PERCENTAGE)));
                int createdAtIndex = cursor.getColumnIndex(COLUMN_BUDGET_CREATED_AT);
                if (!cursor.isNull(createdAtIndex)) {
                    budget.setCreatedAt(cursor.getString(createdAtIndex));
                }

                // Calculate spent amount
                long spent = calculateSpentAmount(userId, budget.getCategoryId(), budget.getStartDate(), budget.getEndDate());
                budget.setSpentAmount(spent);

                budgets.add(budget);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return budgets;
    }

    public ArrayList<BudgetModel> getActiveBudgets(int userId, String currentDate) {
        ArrayList<BudgetModel> budgets = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT b.*, l." + COLUMN_LCT_TEN + " as category_name " +
                "FROM " + TABLE_BUDGET + " b " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON b." + COLUMN_BUDGET_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE b." + COLUMN_BUDGET_USER_ID + " = ? " +
                "AND b." + COLUMN_BUDGET_IS_ACTIVE + " = 1 " +
                "AND b." + COLUMN_BUDGET_START_DATE + " <= ? " +
                "AND (b." + COLUMN_BUDGET_END_DATE + " IS NULL OR b." + COLUMN_BUDGET_END_DATE + " >= ?) " +
                "ORDER BY b." + COLUMN_BUDGET_CREATED_AT + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId), currentDate, currentDate});

        if (cursor.moveToFirst()) {
            do {
                BudgetModel budget = new BudgetModel();
                budget.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_ID)));
                budget.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_USER_ID)));
                int categoryIdIndex = cursor.getColumnIndex(COLUMN_BUDGET_CATEGORY_ID);
                if (!cursor.isNull(categoryIdIndex)) {
                    budget.setCategoryId(cursor.getInt(categoryIdIndex));
                }
                budget.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
                budget.setBudgetAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_AMOUNT)));
                budget.setPeriodType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_PERIOD_TYPE)));
                budget.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_START_DATE)));
                int endDateIndex = cursor.getColumnIndex(COLUMN_BUDGET_END_DATE);
                if (!cursor.isNull(endDateIndex)) {
                    budget.setEndDate(cursor.getString(endDateIndex));
                }
                budget.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_IS_ACTIVE)) == 1);
                budget.setAlertPercentage(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_ALERT_PERCENTAGE)));
                int createdAtIndex = cursor.getColumnIndex(COLUMN_BUDGET_CREATED_AT);
                if (!cursor.isNull(createdAtIndex)) {
                    budget.setCreatedAt(cursor.getString(createdAtIndex));
                }

                long spent = calculateSpentAmount(userId, budget.getCategoryId(), budget.getStartDate(), budget.getEndDate());
                budget.setSpentAmount(spent);

                budgets.add(budget);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return budgets;
    }

    public BudgetModel getBudgetById(int budgetId, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT b.*, l." + COLUMN_LCT_TEN + " as category_name " +
                "FROM " + TABLE_BUDGET + " b " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON b." + COLUMN_BUDGET_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE b." + COLUMN_BUDGET_ID + " = ? AND b." + COLUMN_BUDGET_USER_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(budgetId), String.valueOf(userId)});

        BudgetModel budget = null;
        if (cursor.moveToFirst()) {
            budget = new BudgetModel();
            budget.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_ID)));
            budget.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_USER_ID)));
            int categoryIdIndex = cursor.getColumnIndex(COLUMN_BUDGET_CATEGORY_ID);
            if (!cursor.isNull(categoryIdIndex)) {
                budget.setCategoryId(cursor.getInt(categoryIdIndex));
            }
            budget.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
            budget.setBudgetAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_AMOUNT)));
            budget.setPeriodType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_PERIOD_TYPE)));
            budget.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_START_DATE)));
            int endDateIndex = cursor.getColumnIndex(COLUMN_BUDGET_END_DATE);
            if (!cursor.isNull(endDateIndex)) {
                budget.setEndDate(cursor.getString(endDateIndex));
            }
            budget.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_IS_ACTIVE)) == 1);
            budget.setAlertPercentage(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_ALERT_PERCENTAGE)));
            int createdAtIndex = cursor.getColumnIndex(COLUMN_BUDGET_CREATED_AT);
            if (!cursor.isNull(createdAtIndex)) {
                budget.setCreatedAt(cursor.getString(createdAtIndex));
            }

            long spent = calculateSpentAmount(userId, budget.getCategoryId(), budget.getStartDate(), budget.getEndDate());
            budget.setSpentAmount(spent);
        }

        cursor.close();
        db.close();
        return budget;
    }

    public long calculateSpentAmount(int userId, Integer categoryId, String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        long total = 0;

        StringBuilder query = new StringBuilder("SELECT SUM(" + COLUMN_EI_AMOUNT + ") as total FROM " + TABLE_EXPENSE_ITEM +
                " WHERE " + COLUMN_EI_USER_ID + " = ? " +
                "AND " + COLUMN_EI_DATE + " >= ? ");

        ArrayList<String> args = new ArrayList<>();
        args.add(String.valueOf(userId));
        args.add(startDate);

        if (endDate != null && !endDate.isEmpty()) {
            query.append("AND " + COLUMN_EI_DATE + " <= ? ");
            args.add(endDate);
        }

        if (categoryId != null) {
            query.append("AND " + COLUMN_EI_CATEGORY_ID + " = ? ");
            args.add(String.valueOf(categoryId));
        } else {
            query.append("AND " + COLUMN_EI_CATEGORY_ID + " IS NOT NULL ");
        }

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            int totalIndex = cursor.getColumnIndex("total");
            if (!cursor.isNull(totalIndex)) {
                total = cursor.getLong(totalIndex);
            }
        }

        cursor.close();
        db.close();
        return total;
    }

    public ArrayList<BudgetModel> getBudgetsByCategory(int userId, int categoryId, String periodType) {
        ArrayList<BudgetModel> budgets = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT b.*, l." + COLUMN_LCT_TEN + " as category_name " +
                "FROM " + TABLE_BUDGET + " b " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON b." + COLUMN_BUDGET_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE b." + COLUMN_BUDGET_USER_ID + " = ? " +
                "AND b." + COLUMN_BUDGET_CATEGORY_ID + " = ? " +
                "AND b." + COLUMN_BUDGET_PERIOD_TYPE + " = ? " +
                "AND b." + COLUMN_BUDGET_IS_ACTIVE + " = 1 " +
                "ORDER BY b." + COLUMN_BUDGET_CREATED_AT + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{
                String.valueOf(userId),
                String.valueOf(categoryId),
                periodType
        });

        if (cursor.moveToFirst()) {
            do {
                BudgetModel budget = new BudgetModel();
                budget.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_ID)));
                budget.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_USER_ID)));
                budget.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_CATEGORY_ID)));
                budget.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
                budget.setBudgetAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_AMOUNT)));
                budget.setPeriodType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_PERIOD_TYPE)));
                budget.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_START_DATE)));
                int endDateIndex = cursor.getColumnIndex(COLUMN_BUDGET_END_DATE);
                if (!cursor.isNull(endDateIndex)) {
                    budget.setEndDate(cursor.getString(endDateIndex));
                }
                budget.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_IS_ACTIVE)) == 1);
                budget.setAlertPercentage(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUDGET_ALERT_PERCENTAGE)));

                long spent = calculateSpentAmount(userId, categoryId, budget.getStartDate(), budget.getEndDate());
                budget.setSpentAmount(spent);

                budgets.add(budget);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return budgets;
    }

    // ========== CATEGORY STATISTICS METHODS ==========

    public ArrayList<CategoryStatModel> getCategoryStatistics(int userId, String startDate, String endDate) {
        ArrayList<CategoryStatModel> stats = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder(
                "SELECT e." + COLUMN_EI_CATEGORY_ID + ", " +
                "l." + COLUMN_LCT_TEN + " as category_name, " +
                "SUM(e." + COLUMN_EI_AMOUNT + ") as total_amount, " +
                "COUNT(e." + COLUMN_EI_ID + ") as expense_count " +
                "FROM " + TABLE_EXPENSE_ITEM + " e " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON e." + COLUMN_EI_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE e." + COLUMN_EI_USER_ID + " = ? " +
                "AND e." + COLUMN_EI_DATE + " >= ? "
        );

        ArrayList<String> args = new ArrayList<>();
        args.add(String.valueOf(userId));
        args.add(startDate);

        if (endDate != null && !endDate.isEmpty()) {
            query.append("AND e." + COLUMN_EI_DATE + " <= ? ");
            args.add(endDate);
        }

        query.append("AND e." + COLUMN_EI_CATEGORY_ID + " IS NOT NULL ");
        query.append("GROUP BY e." + COLUMN_EI_CATEGORY_ID + " ");
        query.append("ORDER BY total_amount DESC");

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));

        // Calculate total first
        long grandTotal = 0;
        if (cursor.moveToFirst()) {
            do {
                long amount = cursor.getLong(cursor.getColumnIndexOrThrow("total_amount"));
                grandTotal += amount;
            } while (cursor.moveToNext());
        }

        // Reset cursor and create stats
        cursor.moveToFirst();
        if (cursor.moveToFirst()) {
            do {
                CategoryStatModel stat = new CategoryStatModel();
                stat.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_CATEGORY_ID)));
                stat.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
                long amount = cursor.getLong(cursor.getColumnIndexOrThrow("total_amount"));
                stat.setTotalAmount(amount);
                stat.setExpenseCount(cursor.getInt(cursor.getColumnIndexOrThrow("expense_count")));
                
                if (grandTotal > 0) {
                    stat.setPercentage((float) amount / grandTotal * 100f);
                } else {
                    stat.setPercentage(0f);
                }

                stats.add(stat);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return stats;
    }

    // ========== FILTER METHODS ==========

    public ArrayList<ExpenseItemModel> getExpenseItemsWithFilter(int userId, FilterModel filter) {
        ArrayList<ExpenseItemModel> expenseItems = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder(
                "SELECT e.*, l." + COLUMN_LCT_TEN + " as category_name " +
                "FROM " + TABLE_EXPENSE_ITEM + " e " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON e." + COLUMN_EI_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE e." + COLUMN_EI_USER_ID + " = ? "
        );

        ArrayList<String> args = new ArrayList<>();
        args.add(String.valueOf(userId));

        // Amount filter
        if (filter.getMinAmount() != null) {
            query.append("AND e." + COLUMN_EI_AMOUNT + " >= ? ");
            args.add(String.valueOf(filter.getMinAmount()));
        }
        if (filter.getMaxAmount() != null) {
            query.append("AND e." + COLUMN_EI_AMOUNT + " <= ? ");
            args.add(String.valueOf(filter.getMaxAmount()));
        }

        // Date filter
        if (filter.getStartDate() != null && !filter.getStartDate().isEmpty()) {
            query.append("AND e." + COLUMN_EI_DATE + " >= ? ");
            args.add(filter.getStartDate());
        }
        if (filter.getEndDate() != null && !filter.getEndDate().isEmpty()) {
            query.append("AND e." + COLUMN_EI_DATE + " <= ? ");
            args.add(filter.getEndDate());
        }

        // Category filter
        if (filter.getCategoryIds() != null && !filter.getCategoryIds().isEmpty()) {
            query.append("AND e." + COLUMN_EI_CATEGORY_ID + " IN (");
            for (int i = 0; i < filter.getCategoryIds().size(); i++) {
                if (i > 0) query.append(", ");
                query.append("?");
                args.add(String.valueOf(filter.getCategoryIds().get(i)));
            }
            query.append(") ");
        }

        // Search query
        if (filter.getSearchQuery() != null && !filter.getSearchQuery().trim().isEmpty()) {
            String searchQuery = filter.getSearchQuery().trim();
            query.append("AND (e." + COLUMN_EI_NAME + " LIKE ? OR e." + COLUMN_EI_DESCRIPTION + " LIKE ? OR l." + COLUMN_LCT_TEN + " LIKE ?) ");
            String searchPattern = "%" + searchQuery + "%";
            args.add(searchPattern);
            args.add(searchPattern);
            args.add(searchPattern);
        }

        // Sort
        String sortBy = filter.getSortBy() != null ? filter.getSortBy() : "date";
        String sortOrder = filter.getSortOrder() != null ? filter.getSortOrder() : "desc";
        String orderBy = "";
        
        switch (sortBy) {
            case "amount":
                orderBy = "e." + COLUMN_EI_AMOUNT;
                break;
            case "category":
                orderBy = "l." + COLUMN_LCT_TEN;
                break;
            default:
                orderBy = "e." + COLUMN_EI_DATE;
                break;
        }
        
        query.append("ORDER BY " + orderBy + " " + sortOrder.toUpperCase());

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                ExpenseItemModel expenseItem = new ExpenseItemModel();
                expenseItem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_ID)));
                expenseItem.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_USER_ID)));
                expenseItem.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_CATEGORY_ID)));
                expenseItem.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
                expenseItem.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_NAME)));
                expenseItem.setAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EI_AMOUNT)));
                expenseItem.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DESCRIPTION)));
                expenseItem.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DATE)));

                expenseItems.add(expenseItem);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return expenseItems;
    }

    public ArrayList<ExpenseItemModel> getExpensesByDate(int userId, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<ExpenseItemModel> expenseItems = new ArrayList<>();

        String query = "SELECT e.*, l." + COLUMN_LCT_TEN + " as category_name " +
                "FROM " + TABLE_EXPENSE_ITEM + " e " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON e." + COLUMN_EI_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE e." + COLUMN_EI_USER_ID + " = ? " +
                "AND e." + COLUMN_EI_DATE + " = ? " +
                "ORDER BY e." + COLUMN_EI_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId), date});

        if (cursor.moveToFirst()) {
            do {
                ExpenseItemModel expenseItem = new ExpenseItemModel();
                expenseItem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_ID)));
                expenseItem.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_USER_ID)));
                expenseItem.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_CATEGORY_ID)));
                expenseItem.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
                expenseItem.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_NAME)));
                expenseItem.setAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EI_AMOUNT)));
                expenseItem.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DESCRIPTION)));
                expenseItem.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DATE)));

                expenseItems.add(expenseItem);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return expenseItems;
    }

    public long getTotalExpenseByDate(int userId, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT SUM(" + COLUMN_EI_AMOUNT + ") as total FROM " + TABLE_EXPENSE_ITEM +
                " WHERE " + COLUMN_EI_USER_ID + " = ? AND " + COLUMN_EI_DATE + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId), date});
        
        long total = 0;
        if (cursor.moveToFirst()) {
            int totalIndex = cursor.getColumnIndex("total");
            if (!cursor.isNull(totalIndex)) {
                total = cursor.getLong(totalIndex);
            }
        }

        cursor.close();
        db.close();
        return total;
    }

    public ArrayList<ExpenseItemModel> getExpensesByDateRange(int userId, String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<ExpenseItemModel> expenseItems = new ArrayList<>();

        String query = "SELECT e.*, l." + COLUMN_LCT_TEN + " as category_name " +
                "FROM " + TABLE_EXPENSE_ITEM + " e " +
                "LEFT JOIN " + TABLE_LOAICHITIEU + " l ON e." + COLUMN_EI_CATEGORY_ID + " = l." + COLUMN_LCT_ID + " " +
                "WHERE e." + COLUMN_EI_USER_ID + " = ? " +
                "AND e." + COLUMN_EI_DATE + " >= ? " +
                "AND e." + COLUMN_EI_DATE + " <= ? " +
                "ORDER BY e." + COLUMN_EI_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId), startDate, endDate});

        if (cursor.moveToFirst()) {
            do {
                ExpenseItemModel expenseItem = new ExpenseItemModel();
                expenseItem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_ID)));
                expenseItem.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_USER_ID)));
                expenseItem.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EI_CATEGORY_ID)));
                expenseItem.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
                expenseItem.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_NAME)));
                expenseItem.setAmount(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EI_AMOUNT)));
                expenseItem.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DESCRIPTION)));
                expenseItem.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EI_DATE)));

                expenseItems.add(expenseItem);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return expenseItems;
    }
}