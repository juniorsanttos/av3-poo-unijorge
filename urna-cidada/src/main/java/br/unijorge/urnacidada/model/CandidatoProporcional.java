package br.unijorge.urnacidada.model;

/**
 * HERANÇA: candidato a cargo proporcional (ex.: Vereador). Reaproveita tudo de Candidato.
 */
public class CandidatoProporcional extends Candidato {

    public CandidatoProporcional(Cargo cargo, String numero, String nome, String partido) {
        super(cargo, numero, nome, partido);
        if (cargo.getTipo() != TipoCargo.PROPORCIONAL) {
            throw new IllegalArgumentException(cargo.getNome() + " não é um cargo proporcional.");
        }
    }

    @Override
    public TipoCargo getTipo() {
        return TipoCargo.PROPORCIONAL;
    }

    @Override
    public String getDescricaoNaUrna() {
        return getNome() + " (" + getPartido() + ")";
    }
}
