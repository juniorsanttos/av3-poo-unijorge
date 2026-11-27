package br.unijorge.urnacidada.service;

import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.model.Cargo;
import br.unijorge.urnacidada.model.Voto;
import br.unijorge.urnacidada.repository.CandidatoRepository;
import br.unijorge.urnacidada.repository.VotoRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Conta os votos gravados e monta o resultado para a tela final. */
public class Apuracao {

    private final CandidatoRepository candidatoRepository;
    private final VotoRepository votoRepository;

    public Apuracao(CandidatoRepository candidatoRepository, VotoRepository votoRepository) {
        this.candidatoRepository = candidatoRepository;
        this.votoRepository = votoRepository;
    }

    public ResultadoCargo apurar(Cargo cargo) {
        List<Voto> votos = votoRepository.listarPorCargo(cargo);

        Map<String, Integer> contagem = new HashMap<>();
        int brancos = 0;
        int nulos = 0;
        for (Voto voto : votos) {
            switch (voto.getTipo()) {
                case BRANCO -> brancos++;
                case NULO -> nulos++;
                case CANDIDATO -> contagem.merge(voto.getNumeroCandidato(), 1, Integer::sum);
            }
        }

        List<Candidato> candidatos = new ArrayList<>(candidatoRepository.listarPorCargo(cargo));
        candidatos.sort(Comparator.<Candidato>comparingInt(c -> contagem.getOrDefault(c.getNumero(), 0))
                .reversed()
                .thenComparing(Candidato::getNome));

        Map<Candidato, Integer> votosPorCandidato = new LinkedHashMap<>();
        for (Candidato c : candidatos) {
            votosPorCandidato.put(c, contagem.getOrDefault(c.getNumero(), 0));
        }
        return new ResultadoCargo(cargo, votosPorCandidato, brancos, nulos);
    }

    /** Um resultado para cada cargo, na ordem de votação. */
    public List<ResultadoCargo> apurarTodos() {
        List<ResultadoCargo> resultados = new ArrayList<>();
        for (Cargo cargo : Cargo.values()) {
            resultados.add(apurar(cargo));
        }
        return resultados;
    }
}
