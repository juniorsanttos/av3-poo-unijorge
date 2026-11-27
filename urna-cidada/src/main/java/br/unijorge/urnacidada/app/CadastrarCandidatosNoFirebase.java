package br.unijorge.urnacidada.app;

import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.repository.CandidatoRepository;
import br.unijorge.urnacidada.repository.RepositorioException;
import br.unijorge.urnacidada.repository.firebase.CandidatoRepositoryFirebase;
import br.unijorge.urnacidada.repository.firebase.FirebaseConfig;

/**
 * Rode UMA vez (e sempre que mudar a lista de candidatos) para cadastrar os candidatos
 * fictícios na coleção "candidatos" do Firestore. Pode rodar de novo sem duplicar.
 *
 * Uso: executar a classe; opcionalmente passar o caminho da chave como 1º argumento.
 */
public class CadastrarCandidatosNoFirebase {

    public static void main(String[] args) {
        String caminhoChave = args.length > 0 ? args[0] : FirebaseConfig.CAMINHO_PADRAO_CHAVE;
        int status = 0;
        try {
            CandidatoRepository repositorio =
                    new CandidatoRepositoryFirebase(FirebaseConfig.inicializar(caminhoChave));
            for (Candidato c : CandidatosFicticios.todos()) {
                repositorio.salvar(c);
                System.out.println("Cadastrado: " + c.getCargo().getNome() + " " + c.getNumero() + " - " + c);
            }
            System.out.println("Pronto! Candidatos gravados na coleção 'candidatos'.");
        } catch (RepositorioException e) {
            System.err.println("ERRO: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Causa: " + e.getCause());
            }
            status = 1;
        }
        FirebaseConfig.encerrar();
        System.exit(status); // garante que o programa termine mesmo com threads do Firebase abertas
    }
}
