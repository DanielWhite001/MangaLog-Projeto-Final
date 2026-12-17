package com.example.projetofinal.telas;

import android.content.Context;
import android.database.sqlite.SQLiteException;
import android.util.Log;
import android.widget.Toast;

public final class ErroBanco {
    private ErroBanco() {}

    public static void informar(Context contexto, String mensagem, SQLiteException erro) {
        Log.e("MangaLog", mensagem, erro);
        Toast.makeText(contexto, mensagem, Toast.LENGTH_LONG).show();
    }
}
