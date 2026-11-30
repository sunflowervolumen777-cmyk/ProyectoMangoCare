package com.bale.mangocare.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.bale.mangocare.data.model.WalkModel;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MangoCare.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_WALKS = "paseos";
    private static final String COL_ID = "id";
    private static final String COL_PET_ID = "pet_id";
    private static final String COL_PET_NAME = "pet_name";
    private static final String COL_DATE = "date";
    private static final String COL_DURATION = "duration";
    private static final String COL_DISTANCE = "distance";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_WALKS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PET_ID + " TEXT, " +
                COL_PET_NAME + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_DURATION + " INTEGER, " +
                COL_DISTANCE + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WALKS);
        onCreate(db);
    }

    // 1. CREATE
    public void insertarPaseo(WalkModel walk) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PET_ID, walk.getPetId());
        values.put(COL_PET_NAME, walk.getPetName());
        values.put(COL_DATE, walk.getDate());
        values.put(COL_DURATION, walk.getDurationSeconds());
        values.put(COL_DISTANCE, walk.getDistanceMeters());
        db.insert(TABLE_WALKS, null, values);
        db.close();
    }

    // 2. READ
    public List<WalkModel> obtenerTodosLosPaseos() {
        List<WalkModel> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WALKS + " ORDER BY id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                WalkModel walk = new WalkModel();
                // Convertimos el ID de int (SQLite) a String (Modelo)
                walk.setId(String.valueOf(cursor.getInt(0)));
                walk.setPetId(cursor.getString(1));
                walk.setPetName(cursor.getString(2));
                walk.setDate(cursor.getString(3));
                walk.setDurationSeconds(cursor.getLong(4));
                walk.setDistanceMeters(cursor.getDouble(5));
                lista.add(walk);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    // 3. UPDATE
    public void actualizarPaseo(int id, double nuevaDistancia) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DISTANCE, nuevaDistancia);
        db.update(TABLE_WALKS, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 4. DELETE
    public void eliminarPaseo(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_WALKS, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}