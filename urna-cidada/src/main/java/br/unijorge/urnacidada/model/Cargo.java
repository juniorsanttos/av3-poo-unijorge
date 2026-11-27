package br.unijorge.urnacidada.model;

/**
 * Cargos em disputa na simulação. A ordem de declaração é a ordem de votação
 * (primeiro Vereador, depois Prefeito), como na urna real.
 *
 * Para trocar os cargos (ex.: Deputado Federal com 4 dígitos e Presidente com 2),
 * basta alterar as constantes abaixo.
 */
public enum Cargo {
    VEREADOR("Vereador", TipoCargo.PROPORCIONAL, 5),
    PREFEITO("Prefeito", TipoCargo.MAJORITARIO, 2);

    private final String nome;
    private final TipoCargo tipo;
    private final int quantidadeDigitos;

    Cargo(String nome, TipoCargo tipo, int quantidadeDigitos) {
        this.nome = nome;
        this.tipo = tipo;
        this.quantidadeDigitos = quantidadeDigitos;
    }

    public String getNome() {
        return nome;
    }

    public TipoCargo getTipo() {
        return tipo;
    }

    public int getQuantidadeDigitos() {
        return quantidadeDigitos;
    }
}
