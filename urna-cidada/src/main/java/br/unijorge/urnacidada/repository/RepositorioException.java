package br.unijorge.urnacidada.repository;

/**
 * Erro ao acessar o armazenamento (ex.: Firebase sem internet, chave inválida).
 * É uma RuntimeException para não obrigar try/catch em todo lugar, mas a interface
 * (Swing) deve capturá-la e mostrar uma mensagem amigável.
 */
public class RepositorioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RepositorioException(String mensagem) {
        super(mensagem);
    }

    public RepositorioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
