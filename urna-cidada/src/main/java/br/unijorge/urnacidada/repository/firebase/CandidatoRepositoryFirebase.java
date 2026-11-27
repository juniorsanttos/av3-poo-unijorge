package br.unijorge.urnacidada.repository.firebase;

import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.model.CandidatoMajoritario;
import br.unijorge.urnacidada.model.CandidatoProporcional;
import br.unijorge.urnacidada.model.Cargo;
import br.unijorge.urnacidada.model.TipoCargo;
import br.unijorge.urnacidada.repository.CandidatoRepository;
import br.unijorge.urnacidada.repository.RepositorioException;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Coleção "candidatos" do Firestore. Id do documento: CARGO_NUMERO (ex.: VEREADOR_91123),
 * por isso cadastrar duas vezes o mesmo candidato não duplica.
 */
public class CandidatoRepositoryFirebase implements CandidatoRepository {

    private static final String COLECAO = "candidatos";

    private final Firestore db;

    public CandidatoRepositoryFirebase(Firestore db) {
        this.db = db;
    }

    @Override
    public void salvar(Candidato candidato) {
        FirestoreUtil.aguardar(
                db.collection(COLECAO).document(candidato.getId()).set(candidato.toMap()),
                "Erro ao salvar o candidato " + candidato.getNome());
    }

    @Override
    public List<Candidato> listarPorCargo(Cargo cargo) {
        QuerySnapshot resultado = FirestoreUtil.aguardar(
                db.collection(COLECAO).whereEqualTo("cargo", cargo.name()).get(),
                "Erro ao buscar os candidatos de " + cargo.getNome());

        List<Candidato> candidatos = new ArrayList<>();
        for (QueryDocumentSnapshot doc : resultado.getDocuments()) {
            candidatos.add(converter(doc));
        }
        candidatos.sort(Comparator.comparing(Candidato::getNumero));
        return candidatos;
    }

    /** Monta o objeto certo (Proporcional ou Majoritário) conforme o campo "tipo" do documento. */
    private Candidato converter(DocumentSnapshot doc) {
        try {
            Cargo cargo = Cargo.valueOf(doc.getString("cargo"));
            TipoCargo tipo = TipoCargo.valueOf(doc.getString("tipo"));
            String numero = doc.getString("numero");
            String nome = doc.getString("nome");
            String partido = doc.getString("partido");

            return switch (tipo) {
                case PROPORCIONAL -> new CandidatoProporcional(cargo, numero, nome, partido);
                case MAJORITARIO -> new CandidatoMajoritario(cargo, numero, nome, partido, doc.getString("nomeVice"));
            };
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new RepositorioException("Documento de candidato inválido no Firestore: " + doc.getId(), e);
        }
    }
}
