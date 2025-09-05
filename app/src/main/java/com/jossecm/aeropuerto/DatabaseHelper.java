package com.jossecm.aeropuerto;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "aeropuerto.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla de usuarios
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NOMBRE = "nombre";
    private static final String COLUMN_APELLIDO = "apellido";
    private static final String COLUMN_NACIONALIDAD = "nacionalidad";
    private static final String COLUMN_PASAPORTE = "pasaporte";
    private static final String COLUMN_TIENE_FOTO = "tiene_foto";
    private static final String COLUMN_TIENE_HUELLA = "tiene_huella";
    private static final String COLUMN_TIENE_RETINA = "tiene_retina";
    private static final String COLUMN_TIEMPO_REGISTRO = "tiempo_registro";
    private static final String COLUMN_FECHA_REGISTRO = "fecha_registro";
    private static final String COLUMN_ES_BORRADOR = "es_borrador";

    private static DatabaseHelper instance;

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableSQL = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NOMBRE + " TEXT NOT NULL, " +
                COLUMN_APELLIDO + " TEXT NOT NULL, " +
                COLUMN_NACIONALIDAD + " TEXT NOT NULL, " +
                COLUMN_PASAPORTE + " TEXT NOT NULL, " +
                COLUMN_TIENE_FOTO + " INTEGER DEFAULT 0, " +
                COLUMN_TIENE_HUELLA + " INTEGER DEFAULT 0, " +
                COLUMN_TIENE_RETINA + " INTEGER DEFAULT 0, " +
                COLUMN_TIEMPO_REGISTRO + " INTEGER NOT NULL, " +
                COLUMN_FECHA_REGISTRO + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COLUMN_ES_BORRADOR + " INTEGER DEFAULT 0" +
                ")";
        db.execSQL(createTableSQL);

        // Crear índice para nacionalidad y tiempo para optimizar consultas
        db.execSQL("CREATE INDEX idx_nacionalidad ON " + TABLE_USERS + " (" + COLUMN_NACIONALIDAD + ")");
        db.execSQL("CREATE INDEX idx_tiempo ON " + TABLE_USERS + " (" + COLUMN_TIEMPO_REGISTRO + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    public long insertUser(UserRecord user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOMBRE, user.getNombre());
        values.put(COLUMN_APELLIDO, user.getApellido());
        values.put(COLUMN_NACIONALIDAD, user.getNacionalidad());
        values.put(COLUMN_PASAPORTE, user.getPasaporte());
        values.put(COLUMN_TIENE_FOTO, user.isTieneFoto() ? 1 : 0);
        values.put(COLUMN_TIENE_HUELLA, user.isTieneHuella() ? 1 : 0);
        values.put(COLUMN_TIENE_RETINA, user.isTieneRetina() ? 1 : 0);
        values.put(COLUMN_TIEMPO_REGISTRO, user.getTiempoRegistro());
        values.put(COLUMN_ES_BORRADOR, user.isEsBorrador() ? 1 : 0);

        return db.insert(TABLE_USERS, null, values);
    }

    public List<UserRecord> getAllUsers() {
        List<UserRecord> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS, null, COLUMN_ES_BORRADOR + " = 0",
                null, null, null, COLUMN_FECHA_REGISTRO + " DESC");

        if (cursor.moveToFirst()) {
            do {
                users.add(cursorToUser(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return users;
    }

    public List<UserRecord> getUsersByNacionality(String nacionalidad) {
        List<UserRecord> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS, null,
                COLUMN_NACIONALIDAD + " = ? AND " + COLUMN_ES_BORRADOR + " = 0",
                new String[]{nacionalidad}, null, null, COLUMN_FECHA_REGISTRO + " DESC");

        if (cursor.moveToFirst()) {
            do {
                users.add(cursorToUser(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return users;
    }

    public double getAverageTimeByNationality(String nacionalidad) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT AVG(" + COLUMN_TIEMPO_REGISTRO + ") FROM " + TABLE_USERS +
                " WHERE " + COLUMN_NACIONALIDAD + " = ? AND " + COLUMN_ES_BORRADOR + " = 0",
                new String[]{nacionalidad});

        double average = 0;
        if (cursor.moveToFirst()) {
            average = cursor.getDouble(0);
        }
        cursor.close();
        return average;
    }

    public List<String> getDistinctNationalities() {
        List<String> nationalities = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT DISTINCT " + COLUMN_NACIONALIDAD +
                " FROM " + TABLE_USERS + " WHERE " + COLUMN_ES_BORRADOR + " = 0 " +
                " ORDER BY " + COLUMN_NACIONALIDAD, null);

        if (cursor.moveToFirst()) {
            do {
                nationalities.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return nationalities;
    }

    private UserRecord cursorToUser(Cursor cursor) {
        UserRecord user = new UserRecord();
        user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        user.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)));
        user.setApellido(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APELLIDO)));
        user.setNacionalidad(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NACIONALIDAD)));
        user.setPasaporte(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASAPORTE)));
        user.setTieneFoto(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TIENE_FOTO)) == 1);
        user.setTieneHuella(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TIENE_HUELLA)) == 1);
        user.setTieneRetina(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TIENE_RETINA)) == 1);
        user.setTiempoRegistro(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIEMPO_REGISTRO)));
        user.setFechaRegistro(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA_REGISTRO)));
        user.setEsBorrador(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ES_BORRADOR)) == 1);
        return user;
    }
}
