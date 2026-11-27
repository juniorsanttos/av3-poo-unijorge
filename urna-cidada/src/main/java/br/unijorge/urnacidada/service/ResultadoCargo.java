package br.unijorge.urnacidada.service;

import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.model.Cargo;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/** Resultado da apuração de um cargo. Os candidatos já vêm ordenados do mais votado ao menos votado. */
public class ResultadoCargo {

    private final Cargo cargo;
    private final Map<Candidato, Integer> votosPorCandidato;
    private final int brancos;
    private final int nulos;

    public ResultadoCargo(Cargo cargo, Map<Candidato, Integer> votosPorCandidato, int brancos, int nulos) {
        this.cargo = cargo;
        this.votosPorCandidato = Collections.unmodifiableMap(votosPorCandidato);
        this.brancos = brancos;
        this.nulos = nulos;
    }

    public Cargo getCargo() {
        return cargo;
    }

    /** Mapa ordenado: candidato -> quantidade de votos (inclui quem teve 0 votos). */
    public Map<Candidato, Integer> getVotosPorCandidato() {
        return votosPorCandidato;
    }

    public int getBrancos() {
        return brancos;
    }

    public int getNulos() {
        return nulos;
    }

    public int getTotalVotosCandidatos() {
        int soma = 0;
        for (int v : votosPorCandidato.values()) {
            soma += v;
        }
        return soma;
    }

    public int getTotalVotos() {
        return getTotalVotosCandidatos() + brancos + nulos;
    }

    /** Candidato com mais votos (em empate, o primeiro da lista). Vazio se ninguém foi votado. */
    public Optional<Candidato> getMaisVotado() {
        if (getTotalVotosCandidatos() == 0) {
            return Optional.empty();
        }
        return Optional.of(votosPorCandidato.keySet().iterator().next());
    }
}
