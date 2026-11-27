package br.unijorge.urnacidada.repository.memoria;

import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.model.Cargo;
import br.unijorge.urnacidada.repository.CandidatoRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Guarda candidatos só na memória. Útil para testar a interface sem internet/Firebase. */
public class CandidatoRepositoryMemoria implements CandidatoRepository {

    private final Map<String, Candidato> candidatos = new LinkedHashMap<>();

    public CandidatoRepositoryMemoria() {
    }

    public CandidatoRepositoryMemoria(Collection<? extends Candidato> iniciais) {
        for (Candidato c : iniciais) {
            candidatos.put(c.getId(), c);
        }
    }

    @Override
    public synchronized void salvar(Candidato candidato) {
        candidatos.put(candidato.getId(), candidato);
    }

    @Override
    public synchronized List<Candidato> listarPorCargo(Cargo cargo) {
        List<Candidato> resultado = new ArrayList<>();
        for (Candidato c : candidatos.values()) {
            if (c.getCargo() == cargo) {
                resultado.add(c);
            }
        }
        resultado.sort(Comparator.comparing(Candidato::getNumero));
        return resultado;
    }
}
