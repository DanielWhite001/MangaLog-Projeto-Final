package com.example.projetofinal.modelo;

/** Valida os campos de uma resenha antes do cadastro ou da edição. */
public final class Validador {

    private Validador() {}

    /**
     * Remove espaços nas extremidades e verifica os limites em pontos de código Unicode.
     * @param id identificador existente ou zero para cadastro
     * @param titulo nome da obra, de 1 a 100 caracteres
     * @param nota número inteiro de 1 a 10 em formato de texto
     * @param texto opinião do leitor, de 1 a 2.000 caracteres
     * @return resenha com os campos tratados e a nota convertida em inteiro
     * @throws DadosInvalidosException se algum campo não cumprir as regras
     */
    public static Review validar(long id, String titulo,
                                 String nota, String texto)
            throws DadosInvalidosException {

        String nome = limpar(titulo);
        String opiniao = limpar(texto);
        String pontuacao = limpar(nota);

        if (nome.isEmpty() || tamanho(nome) > 100) {
            throw new DadosInvalidosException(
                    "Digite um título de 1 a 100 caracteres.");
        }

        if (!pontuacao.matches("[1-9]|10")) {
            throw new DadosInvalidosException(
                    "Digite uma nota inteira de 1 a 10.");
        }

        if (opiniao.isEmpty() || tamanho(opiniao) > 2000) {
            throw new DadosInvalidosException(
                    "Escreva uma resenha de 1 a 2.000 caracteres.");
        }

        return new Review(id, nome,
                Integer.parseInt(pontuacao), opiniao);
    }

    private static int tamanho(String valor) {
        return valor.codePointCount(0, valor.length());
    }

    private static String limpar(String valor) {
        return valor == null ? "" :
                valor.replaceAll("^[\\s\\p{Z}]+|[\\s\\p{Z}]+$", "");
    }
}