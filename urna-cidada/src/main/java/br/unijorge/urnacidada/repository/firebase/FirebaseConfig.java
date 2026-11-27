package br.unijorge.urnacidada.repository.firebase;

import br.unijorge.urnacidada.repository.RepositorioException;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Conexão única com o Cloud Firestore.
 *
 * A chave da conta de serviço (JSON) baixada no console do Firebase deve ficar em
 * config/serviceAccountKey.json. NUNCA envie esse arquivo para o GitHub (já está no .gitignore).
 */
public final class FirebaseConfig {

    public static final String CAMINHO_PADRAO_CHAVE = "config/serviceAccountKey.json";

    private static Firestore firestore;

    private FirebaseConfig() {
    }

    public static synchronized Firestore inicializar(String caminhoChave) {
        if (firestore != null) {
            return firestore;
        }
        try (InputStream chave = new FileInputStream(caminhoChave)) {
            FirebaseOptions opcoes = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(chave))
                    .build();
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(opcoes);
            }
            firestore = FirestoreClient.getFirestore();
            return firestore;
        } catch (IOException e) {
            throw new RepositorioException("Não foi possível ler a chave do Firebase em '"
                    + caminhoChave + "'. Veja o README (passo de configuração do Firebase).", e);
        }
    }

    public static synchronized Firestore getFirestore() {
        if (firestore == null) {
            throw new IllegalStateException("Firebase não inicializado. Chame FirebaseConfig.inicializar(...) antes.");
        }
        return firestore;
    }

    /** Fecha a conexão (chame ao encerrar o programa). */
    public static synchronized void encerrar() {
        for (FirebaseApp app : FirebaseApp.getApps()) {
            app.delete();
        }
        firestore = null;
    }
}
