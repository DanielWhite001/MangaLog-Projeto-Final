package com.example.projetofinal.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class Banco extends SQLiteOpenHelper {

    private static final String NOME = "mangalog.db";
    private static final int VERSAO = 2;

    public Banco(Context contexto) {
        super(contexto.getApplicationContext(),
                NOME, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE reviews (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titulo TEXT NOT NULL, " +
                "nota INTEGER NOT NULL CHECK(nota BETWEEN 1 AND 10), " +
                "texto TEXT NOT NULL)");

        criarIndice(db);
    }

    //atualiza o banco
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int antiga, int nova) {

        if (antiga < 2) {
            criarIndice(db);
        }
    }

    // Facilita a ordenação por título
    private void criarIndice(SQLiteDatabase db) {

        db.execSQL("CREATE INDEX IF NOT EXISTS por_titulo " +
                "ON reviews(titulo COLLATE NOCASE)");
    }
}