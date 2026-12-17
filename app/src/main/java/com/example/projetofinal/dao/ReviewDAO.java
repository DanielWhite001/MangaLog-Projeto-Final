package com.example.projetofinal.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;

import com.example.projetofinal.modelo.Review;

import java.util.ArrayList;
import java.util.List;

/** Executa o CRUD das resenhas. Use uma instância por bloco try-with-resources. */
public final class ReviewDAO implements AutoCloseable {

    private final Banco banco;

    /**
     * Prepara o acesso ao banco local.
     * @param contexto contexto Android usado para obter o contexto da aplicação
     */
    public ReviewDAO(Context contexto) {
        banco = new Banco(contexto);
    }

    /**
     * Insere uma resenha com ID gerado pelo SQLite.
     * @param review resenha validada
     * @return ID da nova linha
     */
    public long cadastrar(Review review) {

        return banco.getWritableDatabase()
                .insertOrThrow("reviews", null, valores(review));
    }

    /**
     * Consulta a estante por título, com o maior ID primeiro em caso de empate.
     * @return lista ordenada, vazia quando não há resenhas
     */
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

    /**
     * Busca uma resenha pela chave primária.
     * @param id identificador da resenha
     * @return resenha encontrada ou {@code null} se não existir
     */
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

    /**
     * Atualiza os campos da resenha identificada pelo ID.
     * @param review resenha validada com o ID original
     * @throws SQLiteException se a resenha não existir ou a gravação falhar
     */
    public void editar(Review review) {

        int linhas = banco.getWritableDatabase().update(
                "reviews",
                valores(review),
                "id = ?",
                new String[]{String.valueOf(review.id)}
        );

        verificar(linhas);
    }

    /**
     * Remove a resenha após confirmação na tela.
     * @param id identificador da resenha
     * @throws SQLiteException se a resenha não existir ou a remoção falhar
     */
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

    /** Fecha a conexão mantida pelo auxiliar SQLite. */
    @Override
    public void close() {
        banco.close();
    }
}