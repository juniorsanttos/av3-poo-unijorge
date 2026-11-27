package br.unijorge.urnacidada.app;

import br.unijorge.urnacidada.model.Cargo;
import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.repository.CandidatoRepository;
import br.unijorge.urnacidada.repository.VotoRepository;
import br.unijorge.urnacidada.repository.memoria.CandidatoRepositoryMemoria;
import br.unijorge.urnacidada.repository.memoria.VotoRepositoryMemoria;
import br.unijorge.urnacidada.service.Apuracao;
import br.unijorge.urnacidada.service.ResultadoCargo;
import br.unijorge.urnacidada.service.SituacaoTela;
import br.unijorge.urnacidada.service.Urna;

import java.util.Map;

/**
 * Teste sem interface gráfica e sem internet: simula 3 eleitores e confere a apuração.
 * Rode esta classe para ver se a lógica está certa antes de ligar a tela.
 */
public class TesteConsole {

    private static int falhas = 0;

    public static void main(String[] args) {
        CandidatoRepository candidatos = new CandidatoRepositoryMemoria(CandidatosFicticios.todos());
        VotoRepository votos = new VotoRepositoryMemoria();
        Urna urna = new Urna(candidatos, votos);
        urna.carregarCandidatos();

        // ---- Eleitor 1: Vereador 91123 e Prefeito 92
        digitar(urna, "91123");
        verificar("número completo mostra candidato", urna.getSituacao() == SituacaoTela.CANDIDATO_ENCONTRADO);
        verificar("nome do vereador", urna.getCandidatoSelecionado().map(Candidato::getNome).orElse("").equals("Zé do Abará"));
        urna.confirma();
        verificar("passou para Prefeito", urna.getCargoAtual() == Cargo.PREFEITO && !urna.isFinalizada());
        digitar(urna, "92");
        System.out.println("Tela: " + urna.getCandidatoSelecionado().get().getDescricaoNaUrna());
        urna.confirma();
        verificar("eleitor 1 finalizou", urna.isFinalizada());

        // ---- Eleitor 2: Vereador BRANCO e Prefeito com número inexistente (nulo)
        urna.iniciarNovaVotacao();
        verificar("urna voltou ao Vereador", urna.getCargoAtual() == Cargo.VEREADOR && !urna.isFinalizada());
        verificar("branco aceito sem dígitos", urna.votarEmBranco());
        verificar("digitar depois do branco é ignorado", !urna.digitar(1));
        urna.confirma();
        digitar(urna, "99");
        verificar("número inexistente", urna.getSituacao() == SituacaoTela.NUMERO_NAO_CADASTRADO);
        urna.confirma();
        verificar("eleitor 2 finalizou", urna.isFinalizada());

        // ---- Eleitor 3: erra, corrige, CONFIRMA incompleto não faz nada
        urna.iniciarNovaVotacao();
        digitar(urna, "911");
        verificar("confirma incompleto é ignorado", !urna.confirma());
        urna.corrige();
        verificar("corrige limpou", urna.getDigitosDigitados().isEmpty());
        digitar(urna, "92234");
        verificar("sexto dígito é ignorado", !urna.digitar(7));
        urna.confirma();
        digitar(urna, "91");
        urna.confirma();
        verificar("eleitor 3 finalizou", urna.isFinalizada());

        // ---- Apuração
        Apuracao apuracao = new Apuracao(candidatos, votos);
        System.out.println();
        for (ResultadoCargo r : apuracao.apurarTodos()) {
            System.out.println("=== " + r.getCargo().getNome() + " (total: " + r.getTotalVotos() + ") ===");
            for (Map.Entry<Candidato, Integer> e : r.getVotosPorCandidato().entrySet()) {
                System.out.println("  " + e.getKey().getNumero() + " " + e.getKey().getNome() + ": " + e.getValue());
            }
            System.out.println("  Brancos: " + r.getBrancos() + " | Nulos: " + r.getNulos());
        }

        ResultadoCargo vereador = apuracao.apurar(Cargo.VEREADOR);
        ResultadoCargo prefeito = apuracao.apurar(Cargo.PREFEITO);
        verificar("vereador: 3 votos no total", vereador.getTotalVotos() == 3);
        verificar("vereador: 1 branco", vereador.getBrancos() == 1);
        verificar("vereador: 91123 teve 1 voto", votosDo(vereador, "91123") == 1);
        verificar("vereador: 93345 teve 0 votos", votosDo(vereador, "93345") == 0);
        verificar("prefeito: 1 nulo", prefeito.getNulos() == 1);
        verificar("prefeito: 3 votos no total", prefeito.getTotalVotos() == 3);

        System.out.println();
        System.out.println(falhas == 0 ? "TODOS OS TESTES PASSARAM" : falhas + " TESTE(S) FALHARAM");
        System.exit(falhas == 0 ? 0 : 1);
    }

    private static int votosDo(ResultadoCargo resultado, String numero) {
        for (Map.Entry<Candidato, Integer> e : resultado.getVotosPorCandidato().entrySet()) {
            if (e.getKey().getNumero().equals(numero)) {
                return e.getValue();
            }
        }
        return -1;
    }

    private static void digitar(Urna urna, String numero) {
        for (char c : numero.toCharArray()) {
            urna.digitar(Character.getNumericValue(c));
        }
    }

    private static void verificar(String descricao, boolean condicao) {
        System.out.println((condicao ? "[OK]     " : "[FALHOU] ") + descricao);
        if (!condicao) {
            falhas++;
        }
    }
}
