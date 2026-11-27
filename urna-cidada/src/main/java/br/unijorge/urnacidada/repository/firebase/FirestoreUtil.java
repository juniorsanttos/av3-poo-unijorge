package br.unijorge.urnacidada.repository.firebase;

import br.unijorge.urnacidada.repository.RepositorioException;
import com.google.api.core.ApiFuture;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Espera a resposta do Firestore e converte qualquer falha em RepositorioException. */
final class FirestoreUtil {

    private static final long TEMPO_LIMITE_SEGUNDOS = 20;

    private FirestoreUtil() {
    }

    static <T> T aguardar(ApiFuture<T> futuro, String mensagemErro) {
        try {
            return futuro.get(TEMPO_LIMITE_SEGUNDOS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RepositorioException(mensagemErro + " (operação interrompida)", e);
        } catch (TimeoutException e) {
            throw new RepositorioException(mensagemErro + " (tempo esgotado: verifique a internet)", e);
        } catch (ExecutionException e) {
            throw new RepositorioException(mensagemErro, e.getCause() != null ? e.getCause() : e);
        }
    }
}
