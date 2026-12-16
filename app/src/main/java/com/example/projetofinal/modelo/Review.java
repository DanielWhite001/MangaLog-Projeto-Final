package com.example.projetofinal.modelo;

//review dos mangás que vou adicionar
public final class Review {

    public final long id;
    public final String titulo;
    public final int nota;
    public final String texto;

    public Review(long id, String titulo, int nota, String texto) {
        this.id = id;
        this.titulo = titulo;
        this.nota = nota;
        this.texto = texto;
    }
}