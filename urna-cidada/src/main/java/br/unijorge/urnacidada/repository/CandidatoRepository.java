package br.unijorge.urnacidada.repository;

import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.model.Cargo;

import java.util.List;

/** ABSTRAÇÃO do armazenamento de candidatos: a Urna não sabe se é Firebase ou memória. */
public interface CandidatoRepository {

    /** Grava (ou substitui) o candidato. Chamar duas vezes não duplica. */
    void salvar(Candidato candidato);

    /** Candidatos de um cargo, ordenados pelo número. */
    List<Candidato> listarPorCargo(Cargo cargo);
}
