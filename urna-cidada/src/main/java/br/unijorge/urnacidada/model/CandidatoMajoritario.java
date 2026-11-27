package br.unijorge.urnacidada.model;

import java.util.Map;

/**
 * HERANÇA: candidato a cargo majoritário (ex.: Prefeito). Além do que herda de Candidato,
 * tem um vice. Sobrescreve getDescricaoNaUrna() e toMap() (POLIMORFISMO).
 */
public class CandidatoMajoritario extends Candidato {

    private String nomeVice;

    public CandidatoMajoritario(Cargo cargo, String numero, String nome, String partido, String nomeVice) {
        super(cargo, numero, nome, partido);
        if (cargo.getTipo() != TipoCargo.MAJORITARIO) {
            throw new IllegalArgumentException(cargo.getNome() + " não é um cargo majoritário.");
        }
        setNomeVice(nomeVice);
    }

    @Override
    public TipoCargo getTipo() {
        return TipoCargo.MAJORITARIO;
    }

    @Override
    public String getDescricaoNaUrna() {
        return getNome() + " (" + getPartido() + ") - Vice: " + nomeVice;
    }

    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> dados = super.toMap();
        dados.put("nomeVice", nomeVice);
        return dados;
    }

    public String getNomeVice() {
        return nomeVice;
    }

    public final void setNomeVice(String nomeVice) {
        if (nomeVice == null || nomeVice.isBlank()) {
            throw new IllegalArgumentException("O nome do vice é obrigatório.");
        }
        this.nomeVice = nomeVice.trim();
    }
}
