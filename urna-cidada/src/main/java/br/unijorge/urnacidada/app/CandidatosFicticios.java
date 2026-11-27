package br.unijorge.urnacidada.app;

import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.model.CandidatoMajoritario;
import br.unijorge.urnacidada.model.CandidatoProporcional;
import br.unijorge.urnacidada.model.Cargo;

import java.util.ArrayList;
import java.util.List;

/**
 * Candidatos e partidos 100% FICTÍCIOS (temas de comida baiana), sem ligação com
 * candidatos ou legendas reais, como prevê a proposta (ação apartidária).
 *
 * Partidos: PDA 91 (Acarajé), PCT 92 (Cuscuz), PTP 93 (Tapioca), PDV 94 (Vatapá).
 * Número de Vereador = 2 dígitos do partido + 3 dígitos do candidato. Prefeito = só o partido.
 */
public final class CandidatosFicticios {

    private CandidatosFicticios() {
    }

    public static List<Candidato> todos() {
        List<Candidato> lista = new ArrayList<>();

        // Vereadores (proporcional, 5 dígitos)
        lista.add(new CandidatoProporcional(Cargo.VEREADOR, "91123", "Zé do Abará", "PDA"));
        lista.add(new CandidatoProporcional(Cargo.VEREADOR, "92234", "Tia Cocada", "PCT"));
        lista.add(new CandidatoProporcional(Cargo.VEREADOR, "93345", "Seu Beiju", "PTP"));
        lista.add(new CandidatoProporcional(Cargo.VEREADOR, "94456", "Dona Moqueca", "PDV"));

        // Prefeitos (majoritário, 2 dígitos, com vice)
        lista.add(new CandidatoMajoritario(Cargo.PREFEITO, "91", "Dona Acarajé", "PDA", "Seu Dendê"));
        lista.add(new CandidatoMajoritario(Cargo.PREFEITO, "92", "Seu Cuscuz", "PCT", "Dona Farinha"));
        lista.add(new CandidatoMajoritario(Cargo.PREFEITO, "93", "Tio Tapioca", "PTP", "Seu Coco"));
        lista.add(new CandidatoMajoritario(Cargo.PREFEITO, "94", "Tia Vatapá", "PDV", "Seu Camarão"));

        return lista;
    }
}
