package br.unijorge.urnacidada.repository.memoria;

import br.unijorge.urnacidada.model.Cargo;
import br.unijorge.urnacidada.model.Voto;
import br.unijorge.urnacidada.repository.VotoRepository;

import java.util.ArrayList;
import java.util.List;

/** Guarda votos só na memória (somem ao fechar o programa). */
public class VotoRepositoryMemoria implements VotoRepository {

    private final List<Voto> votos = new ArrayList<>();

    @Override
    public synchronized void salvarTodos(List<Voto> novos) {
        votos.addAll(novos);
    }

    @Override
    public synchronized List<Voto> listarPorCargo(Cargo cargo) {
        List<Voto> resultado = new ArrayList<>();
        for (Voto v : votos) {
            if (v.getCargo() == cargo) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    @Override
    public synchronized void apagarTodos() {
        votos.clear();
    }
}
