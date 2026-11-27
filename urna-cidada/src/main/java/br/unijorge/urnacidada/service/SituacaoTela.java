package br.unijorge.urnacidada.service;

/** O que a tela da urna deve mostrar agora. A interface (Swing) lê isto e decide o que desenhar. */
public enum SituacaoTela {
    /** Nenhum dígito digitado ainda. */
    AGUARDANDO_NUMERO,
    /** Digitando: faltam dígitos. */
    DIGITANDO,
    /** Número completo e candidato encontrado (mostrar nome, partido, vice). */
    CANDIDATO_ENCONTRADO,
    /** Número completo, mas não existe candidato: se confirmar, vira voto NULO. */
    NUMERO_NAO_CADASTRADO,
    /** Eleitor apertou BRANCO. */
    VOTO_BRANCO,
    /** Os dois cargos já foram votados e salvos: mostrar "FIM". */
    VOTACAO_FINALIZADA
}
