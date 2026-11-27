package br.unijorge.urnacidada.app;

import br.unijorge.urnacidada.repository.CandidatoRepository;
import br.unijorge.urnacidada.repository.RepositorioException;
import br.unijorge.urnacidada.repository.VotoRepository;
import br.unijorge.urnacidada.repository.firebase.CandidatoRepositoryFirebase;
import br.unijorge.urnacidada.repository.firebase.FirebaseConfig;
import br.unijorge.urnacidada.repository.firebase.VotoRepositoryFirebase;
import br.unijorge.urnacidada.repository.memoria.CandidatoRepositoryMemoria;
import br.unijorge.urnacidada.repository.memoria.VotoRepositoryMemoria;
import br.unijorge.urnacidada.service.Apuracao;
import br.unijorge.urnacidada.service.Urna;
import com.google.cloud.firestore.Firestore;

/**
 * Ponto de entrada para a interface (Pessoa 3): monta a Urna e a Apuracao já ligadas
 * ao armazenamento escolhido.
 *
 *   SistemaUrna sistema = SistemaUrna.emMemoria();      // para testar a tela sem internet
 *   SistemaUrna sistema = SistemaUrna.comFirebase();    // gravando no Cloud Firestore
 *   SistemaUrna sistema = SistemaUrna.criarComFallback();// tenta Firebase; sem internet usa memória
 */
public final class SistemaUrna {

    private final Urna urna;
    private final Apuracao apuracao;
    private final VotoRepository votoRepository;
    private final boolean usandoFirebase;

    private SistemaUrna(CandidatoRepository candidatos, VotoRepository votos, boolean usandoFirebase) {
        this.urna = new Urna(candidatos, votos);
        this.urna.carregarCandidatos();
        this.apuracao = new Apuracao(candidatos, votos);
        this.votoRepository = votos;
        this.usandoFirebase = usandoFirebase;
    }

    public static SistemaUrna comFirebase() {
        return comFirebase(FirebaseConfig.CAMINHO_PADRAO_CHAVE);
    }

    public static SistemaUrna comFirebase(String caminhoChave) {
        Firestore db = FirebaseConfig.inicializar(caminhoChave);
        return new SistemaUrna(new CandidatoRepositoryFirebase(db), new VotoRepositoryFirebase(db), true);
    }

    public static SistemaUrna emMemoria() {
        return new SistemaUrna(new CandidatoRepositoryMemoria(CandidatosFicticios.todos()),
                new VotoRepositoryMemoria(), false);
    }

    /** Útil na oficina: se a internet cair ou o Firebase não estiver configurado, a urna ainda funciona. */
    public static SistemaUrna criarComFallback() {
        try {
            return comFirebase();
        } catch (RepositorioException | IllegalStateException e) {
            System.err.println("[AVISO] Firebase indisponível (" + e.getMessage()
                    + "). Usando armazenamento em memória: os votos NÃO serão salvos na nuvem.");
            return emMemoria();
        }
    }

    public Urna getUrna() {
        return urna;
    }

    public Apuracao getApuracao() {
        return apuracao;
    }

    public boolean isUsandoFirebase() {
        return usandoFirebase;
    }

    /** Apaga todos os votos gravados (zerar a urna entre uma turma e outra). */
    public void zerarVotos() {
        votoRepository.apagarTodos();
    }

    /** Fecha a conexão com o Firebase. Chame ao fechar a janela principal. */
    public void encerrar() {
        if (usandoFirebase) {
            FirebaseConfig.encerrar();
        }
    }
}
