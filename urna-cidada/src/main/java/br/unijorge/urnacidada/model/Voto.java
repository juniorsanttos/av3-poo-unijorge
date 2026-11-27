package br.unijorge.urnacidada.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Um voto de um cargo. É IMUTÁVEL de propósito (atributos privados e final, só getters):
 * depois de confirmado, ninguém pode alterar um voto.
 *
 * Sigilo: o voto NÃO guarda nome, matrícula nem horário do eleitor. Só cargo, tipo e número.
 */
public final class Voto {

    private final Cargo cargo;
    private final TipoVoto tipo;
    private final String numeroCandidato; // null quando o voto é branco ou nulo

    public Voto(Cargo cargo, TipoVoto tipo, String numeroCandidato) {
        if (cargo == null || tipo == null) {
            throw new IllegalArgumentException("Cargo e tipo do voto são obrigatórios.");
        }
        if (tipo == TipoVoto.CANDIDATO && (numeroCandidato == null || numeroCandidato.isBlank())) {
            throw new IllegalArgumentException("Voto em candidato precisa do número do candidato.");
        }
        this.cargo = cargo;
        this.tipo = tipo;
        this.numeroCandidato = (tipo == TipoVoto.CANDIDATO) ? numeroCandidato : null;
    }

    public static Voto paraCandidato(Candidato candidato) {
        return new Voto(candidato.getCargo(), TipoVoto.CANDIDATO, candidato.getNumero());
    }

    public static Voto emBranco(Cargo cargo) {
        return new Voto(cargo, TipoVoto.BRANCO, null);
    }

    public static Voto nulo(Cargo cargo) {
        return new Voto(cargo, TipoVoto.NULO, null);
    }

    public Cargo getCargo() {
        return cargo;
    }

    public TipoVoto getTipo() {
        return tipo;
    }

    public String getNumeroCandidato() {
        return numeroCandidato;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("cargo", cargo.name());
        dados.put("tipo", tipo.name());
        dados.put("numero", numeroCandidato);
        return dados;
    }

    @Override
    public String toString() {
        return cargo.getNome() + ": " + tipo + (numeroCandidato != null ? " " + numeroCandidato : "");
    }
}
