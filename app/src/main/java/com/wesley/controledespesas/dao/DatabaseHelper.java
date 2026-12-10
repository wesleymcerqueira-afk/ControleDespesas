package com.wesley.controledespesas.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Gerencia a criação e atualização do banco de dados SQLite local do aplicativo.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "financas_pessoais.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_DESPESAS = "despesas";
    public static final String COL_ID = "id";
    public static final String COL_DESCRICAO = "descricao";
    public static final String COL_VALOR = "valor";
    public static final String COL_CATEGORIA = "categoria";
    public static final String COL_DATA = "data";

    private static final String SQL_CREATE_TABLE =
            "CREATE TABLE " + TABLE_DESPESAS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_DESCRICAO + " TEXT NOT NULL, " +
                    COL_VALOR + " REAL NOT NULL, " +
                    COL_CATEGORIA + " TEXT NOT NULL, " +
                    COL_DATA + " TEXT NOT NULL)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DESPESAS);
        onCreate(db);
    }
}