package com.example.projetofinal.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;

import com.example.projetofinal.modelo.Review;

import java.util.ArrayList;
import java.util.List;

public final class ReviewDAO implements AutoCloseable {

    private final Banco banco;

    public ReviewDAO(Context contexto) {
        banco = new Banco(contexto);
    }

    // Cadastra uma nova resenha
    public long cadastrar(Review review) {

        return banco.getWritableDatabase()
                .insertOrThrow("reviews", null, valores(review));
    }

    // Lista todas as resenhas em ordem alfabética
    public List<Review> listar() {

        List<Review> lista = new ArrayList<>();

        String sql = "SELECT * FROM reviews " +
                "ORDER BY titulo COLLATE NOCASE, id DESC";

        try (Cursor cursor = banco.getReadableDatabase()
                .rawQuery(sql, null)) {

            while (cursor.moveToNext()) {
                lista.add(ler(cursor));
            }
        }

        return lista;
    }

    // Busca uma resenha pelo ID
    public Review buscarPorId(long id) {

        String sql = "SELECT * FROM reviews WHERE id = ?";

        try (Cursor cursor = banco.getReadableDatabase()
                .rawQuery(sql, new String[]{String.valueOf(id)})) {

            if (cursor.moveToFirst()) {
                return ler(cursor);
            }

            return null;
        }
    }

    // Atualiza uma resenha existente
    public void editar(Review review) {

        int linhas = banco.getWritableDatabase().update(
                "reviews",
                valores(review),
                "id = ?",
                new String[]{String.valueOf(review.id)}
        );

        verificar(linhas);
    }

    // Exclui uma resenha pelo ID
    public void excluir(long id) {

        int linhas = banco.getWritableDatabase().delete(
                "reviews",
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        verificar(linhas);
    }

    // Prepara os dados para gravação no banco
    private ContentValues valores(Review review) {

        ContentValues dados = new ContentValues();

        dados.put("titulo", review.titulo);
        dados.put("nota", review.nota);
        dados.put("texto", review.texto);

        return dados;
    }

    // Transforma uma linha do banco em um objeto Review
    private Review ler(Cursor cursor) {

        long id = cursor.getLong(
                cursor.getColumnIndexOrThrow("id"));

        String titulo = cursor.getString(
                cursor.getColumnIndexOrThrow("titulo"));

        int nota = cursor.getInt(
                cursor.getColumnIndexOrThrow("nota"));

        String texto = cursor.getString(
                cursor.getColumnIndexOrThrow("texto"));

        return new Review(id, titulo, nota, texto);
    }

    // Verifica se a operação foi realizada
    private void verificar(int linhas) {

        if (linhas != 1) {
            throw new SQLiteException("Resenha não encontrada");
        }
    }

    // Fecha a conexão com o banco
    @Override
    public void close() {
        banco.close();
    }
}