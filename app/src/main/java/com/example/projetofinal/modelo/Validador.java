package com.example.projetofinal.modelo;

//- Impede títulos vazios
//- Aceita só notas de 1 a 10
//- Limite de 2.000 caracteres
//- Remove espaços desnecessários
// - verifica se os dados seguem as regras
public final class Validador {

    public static Review validar(long id, String titulo,
                                 String nota, String texto)
            throws DadosInvalidosException {

        String nome = limpar(titulo);
        String opiniao = limpar(texto);
        String pontuacao = limpar(nota);

        if (nome.isEmpty() || nome.length() > 100) {
            throw new DadosInvalidosException(
                    "Digite um título de 1 a 100 caracteres.");
        }

        if (!pontuacao.matches("[1-9]|10")) {
            throw new DadosInvalidosException(
                    "Digite uma nota inteira de 1 a 10.");
        }

        if (opiniao.isEmpty() || opiniao.length() > 2000) {
            throw new DadosInvalidosException(
                    "Escreva uma resenha de 1 a 2.000 caracteres.");
        }

        return new Review(id, nome,
                Integer.parseInt(pontuacao), opiniao);
    }

    private static String limpar(String valor) {
        return valor == null ? "" :
                valor.replaceAll("^[\\s\\p{Z}]+|[\\s\\p{Z}]+$", "");
    }
}