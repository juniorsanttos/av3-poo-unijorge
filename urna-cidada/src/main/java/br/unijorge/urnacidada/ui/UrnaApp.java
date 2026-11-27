package br.unijorge.urnacidada.ui;

import br.unijorge.urnacidada.app.SistemaUrna;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Abre a urna com interface gráfica.
 *
 *   (sem argumento)  tenta o Firebase; se falhar, usa memória (criarComFallback)
 *   --memoria        força o modo memória (para testar sem internet)
 *   --firebase       exige o Firebase; se falhar, mostra o erro e fecha
 */
public class UrnaApp {

    public static void main(String[] args) {
        String modo = args.length > 0 ? args[0] : "";

        // Conectar ao Firebase pode demorar: faz isso antes de abrir a janela.
        SistemaUrna sistema;
        try {
            sistema = switch (modo) {
                case "--memoria" -> SistemaUrna.emMemoria();
                case "--firebase" -> SistemaUrna.comFirebase();
                default -> SistemaUrna.criarComFallback();
            };
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível iniciar a urna:\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        final SistemaUrna sistemaPronto = sistema;
        SwingUtilities.invokeLater(() -> {
            try {
                // Look and feel padrão do Java: garante as cores dos botões em qualquer sistema.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new TelaUrna(sistemaPronto).setVisible(true);
        });
    }
}
