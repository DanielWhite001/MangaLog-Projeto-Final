package com.example.projetofinal.modelo;

//mensagem informando que o campo foi preenchido de foram errada
public class DadosInvalidosException extends Exception {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}