package br.unijorge.urnacidada.repository.firebase;

import br.unijorge.urnacidada.model.Cargo;
import br.unijorge.urnacidada.model.TipoVoto;
import br.unijorge.urnacidada.model.Voto;
import br.unijorge.urnacidada.repository.RepositorioException;
import br.unijorge.urnacidada.repository.VotoRepository;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

/**
 * Coleção "votos" do Firestore. Cada documento tem id aleatório e só os campos
 * cargo, tipo e numero: não existe nada que ligue o voto a um eleitor (sigilo do voto),
 * nem horário, para que a ordem dos votos também não seja recuperável.
 */
public class VotoRepositoryFirebase implements VotoRepository {

    private static final String COLECAO = "votos";
    private static final int LIMITE_LOTE = 500; // limite de operações por lote no Firestore

    private final Firestore db;

    public VotoRepositoryFirebase(Firestore db) {
        this.db = db;
    }

    @Override
    public void salvarTodos(List<Voto> votos) {
        WriteBatch lote = db.batch(); // tudo ou nada: ou grava os dois votos ou nenhum
        for (Voto voto : votos) {
            lote.set(db.collection(COLECAO).document(), voto.toMap());
        }
        FirestoreUtil.aguardar(lote.commit(), "Erro ao registrar os votos");
    }

    @Override
    public List<Voto> listarPorCargo(Cargo cargo) {
        QuerySnapshot resultado = FirestoreUtil.aguardar(
                db.collection(COLECAO).whereEqualTo("cargo", cargo.name()).get(),
                "Erro ao buscar os votos de " + cargo.getNome());

        List<Voto> votos = new ArrayList<>();
        for (QueryDocumentSnapshot doc : resultado.getDocuments()) {
            try {
                votos.add(new Voto(cargo, TipoVoto.valueOf(doc.getString("tipo")), doc.getString("numero")));
            } catch (IllegalArgumentException | NullPointerException e) {
                throw new RepositorioException("Documento de voto inválido no Firestore: " + doc.getId(), e);
            }
        }
        return votos;
    }

    @Override
    public void apagarTodos() {
        while (true) {
            List<QueryDocumentSnapshot> docs = FirestoreUtil.aguardar(
                    db.collection(COLECAO).limit(LIMITE_LOTE).get(),
                    "Erro ao apagar os votos").getDocuments();
            if (docs.isEmpty()) {
                return;
            }
            WriteBatch lote = db.batch();
            for (QueryDocumentSnapshot doc : docs) {
                lote.delete(doc.getReference());
            }
            FirestoreUtil.aguardar(lote.commit(), "Erro ao apagar os votos");
        }
    }
}
