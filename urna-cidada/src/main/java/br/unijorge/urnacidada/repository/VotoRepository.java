package br.unijorge.urnacidada.repository;

import br.unijorge.urnacidada.model.Cargo;
import br.unijorge.urnacidada.model.Voto;

import java.util.List;

/** ABSTRAÇÃO do armazenamento de votos. */
public interface VotoRepository {

    /** Grava todos os votos de um eleitor de uma vez (tudo ou nada). */
    void salvarTodos(List<Voto> votos);

    List<Voto> listarPorCargo(Cargo cargo);

    /** Apaga todos os votos (para zerar a urna entre uma turma e outra). */
    void apagarTodos();
}
