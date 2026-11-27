package br.unijorge.urnacidada.service;

import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.model.Cargo;
import br.unijorge.urnacidada.model.Voto;
import br.unijorge.urnacidada.repository.CandidatoRepository;
import br.unijorge.urnacidada.repository.VotoRepository;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Lógica da votação de UM eleitor por vez, igual à urna real:
 * vota em Vereador, depois em Prefeito, e só no final os votos são gravados.
 *
 * Fluxo para a interface:
 *   digitar(n) / votarEmBranco() / corrige() / confirma()  -> alteram o estado
 *   getSituacao(), getDigitosFormatados(), getCandidatoSelecionado()... -> leem o estado
 *
 * Depois que isFinalizada() for true, chame iniciarNovaVotacao() para o próximo eleitor.
 */
public class Urna {

    private final CandidatoRepository candidatoRepository;
    private final VotoRepository votoRepository;

    private final List<Cargo> ordemDosCargos = List.of(Cargo.values());
    private final Map<Cargo, List<Candidato>> candidatosPorCargo = new EnumMap<>(Cargo.class);

    private final List<Voto> votosDoEleitor = new ArrayList<>();
    private final StringBuilder digitos = new StringBuilder();
    private int posicaoCargo = 0;
    private boolean votoEmBranco = false;
    private boolean finalizada = false;

    public Urna(CandidatoRepository candidatoRepository, VotoRepository votoRepository) {
        this.candidatoRepository = candidatoRepository;
        this.votoRepository = votoRepository;
    }

    /**
     * Busca os candidatos uma única vez (não consulta o banco a cada tecla).
     * @throws IllegalStateException se algum cargo estiver sem candidatos
     */
    public void carregarCandidatos() {
        candidatosPorCargo.clear();
        for (Cargo cargo : ordemDosCargos) {
            List<Candidato> lista = new ArrayList<>(candidatoRepository.listarPorCargo(cargo));
            if (lista.isEmpty()) {
                throw new IllegalStateException("Nenhum candidato cadastrado para o cargo " + cargo.getNome()
                        + ". Rode CadastrarCandidatosNoFirebase primeiro.");
            }
            candidatosPorCargo.put(cargo, lista);
        }
    }

    /** Prepara a urna para o próximo eleitor. */
    public void iniciarNovaVotacao() {
        votosDoEleitor.clear();
        posicaoCargo = 0;
        finalizada = false;
        limparEntrada();
    }

    // ---------------------------------------------------------------- teclado

    /** Tecla numérica (0 a 9). Retorna false se a tecla foi ignorada. */
    public boolean digitar(int digito) {
        if (finalizada || votoEmBranco || digito < 0 || digito > 9) {
            return false;
        }
        if (digitos.length() >= getQuantidadeDigitos()) {
            return false;
        }
        digitos.append(digito);
        return true;
    }

    /** Tecla BRANCO: só vale se ainda não foi digitado nenhum número. */
    public boolean votarEmBranco() {
        if (finalizada || digitos.length() > 0) {
            return false;
        }
        votoEmBranco = true;
        return true;
    }

    /** Tecla CORRIGE: apaga o que foi digitado (ou o BRANCO) do cargo atual. */
    public void corrige() {
        if (!finalizada) {
            limparEntrada();
        }
    }

    /**
     * Tecla CONFIRMA. Retorna false se ainda não dá para confirmar (número incompleto).
     * Ao confirmar o último cargo, grava os votos; se der erro de conexão lança
     * RepositorioException e o eleitor pode apertar CONFIRMA de novo (nada é perdido).
     */
    public boolean confirma() {
        if (finalizada) {
            return false;
        }
        Voto voto = montarVotoAtual();
        if (voto == null) {
            return false;
        }

        votosDoEleitor.add(voto);
        boolean ultimoCargo = posicaoCargo == ordemDosCargos.size() - 1;

        if (ultimoCargo) {
            try {
                votoRepository.salvarTodos(votosDoEleitor);
            } catch (RuntimeException e) {
                votosDoEleitor.remove(votosDoEleitor.size() - 1); // desfaz para poder tentar de novo
                throw e;
            }
            finalizada = true;
            limparEntrada();
            votosDoEleitor.clear(); // a urna não guarda o voto em memória depois de gravar
        } else {
            posicaoCargo++;
            limparEntrada();
        }
        return true;
    }

    // ------------------------------------------------------- estado para a tela

    public boolean isFinalizada() {
        return finalizada;
    }

    /** Cargo em votação. Depois de finalizada, continua devolvendo o último cargo. */
    public Cargo getCargoAtual() {
        return ordemDosCargos.get(posicaoCargo);
    }

    /** 1 para o primeiro cargo, 2 para o segundo... */
    public int getNumeroDoCargoAtual() {
        return posicaoCargo + 1;
    }

    public int getTotalDeCargos() {
        return ordemDosCargos.size();
    }

    public int getQuantidadeDigitos() {
        return getCargoAtual().getQuantidadeDigitos();
    }

    /** Dígitos já digitados, ex.: "91". */
    public String getDigitosDigitados() {
        return digitos.toString();
    }

    /** Dígitos com "_" nos que faltam, ex.: "91___". */
    public String getDigitosFormatados() {
        StringBuilder sb = new StringBuilder(digitos);
        while (sb.length() < getQuantidadeDigitos()) {
            sb.append('_');
        }
        return sb.toString();
    }

    public boolean isVotoEmBranco() {
        return votoEmBranco;
    }

    /** Candidato correspondente ao número completo digitado (vazio se incompleto ou inexistente). */
    public Optional<Candidato> getCandidatoSelecionado() {
        if (votoEmBranco || digitos.length() < getQuantidadeDigitos()) {
            return Optional.empty();
        }
        return buscarCandidato(getCargoAtual(), digitos.toString());
    }

    public SituacaoTela getSituacao() {
        if (finalizada) {
            return SituacaoTela.VOTACAO_FINALIZADA;
        }
        if (votoEmBranco) {
            return SituacaoTela.VOTO_BRANCO;
        }
        if (digitos.length() == 0) {
            return SituacaoTela.AGUARDANDO_NUMERO;
        }
        if (digitos.length() < getQuantidadeDigitos()) {
            return SituacaoTela.DIGITANDO;
        }
        return getCandidatoSelecionado().isPresent()
                ? SituacaoTela.CANDIDATO_ENCONTRADO
                : SituacaoTela.NUMERO_NAO_CADASTRADO;
    }

    // ---------------------------------------------------------------- internos

    private Voto montarVotoAtual() {
        Cargo cargo = getCargoAtual();
        if (votoEmBranco) {
            return Voto.emBranco(cargo);
        }
        if (digitos.length() < cargo.getQuantidadeDigitos()) {
            return null; // número incompleto: CONFIRMA não faz nada
        }
        Optional<Candidato> candidato = buscarCandidato(cargo, digitos.toString());
        return candidato.isPresent() ? Voto.paraCandidato(candidato.get()) : Voto.nulo(cargo);
    }

    private Optional<Candidato> buscarCandidato(Cargo cargo, String numero) {
        for (Candidato c : candidatosPorCargo.getOrDefault(cargo, List.of())) {
            if (c.getNumero().equals(numero)) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    private void limparEntrada() {
        digitos.setLength(0);
        votoEmBranco = false;
    }
}
