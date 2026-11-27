package br.unijorge.urnacidada.ui;

import br.unijorge.urnacidada.app.SistemaUrna;
import br.unijorge.urnacidada.model.Candidato;
import br.unijorge.urnacidada.model.CandidatoMajoritario;
import br.unijorge.urnacidada.repository.RepositorioException;
import br.unijorge.urnacidada.service.ResultadoCargo;
import br.unijorge.urnacidada.service.Urna;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * Interface gráfica (Swing) da urna. Só LÊ o estado da classe Urna (Pessoa 2) e repassa
 * os cliques dos botões; toda a regra da votação continua no back-end.
 *
 * Telas (CardLayout): inicio -> votacao -> fim -> inicio, e resultado (mesário).
 */
public class TelaUrna extends JFrame {

    private static final Color VERDE = new Color(0x2E, 0x9E, 0x3F);
    private static final Color LARANJA = new Color(0xF2, 0x8C, 0x28);
    private static final Color TECLADO = new Color(0x3A, 0x3A, 0x3A);
    private static final Font FONTE = new Font(Font.SANS_SERIF, Font.PLAIN, 20);
    private static final Font FONTE_NEGRITO = new Font(Font.SANS_SERIF, Font.BOLD, 22);

    private final SistemaUrna sistema;
    private final Urna urna;

    private final CardLayout cards = new CardLayout();
    private final JPanel raiz = new JPanel(cards);

    /** true enquanto o voto está sendo gravado (Firebase): teclas ignoradas. */
    private boolean ocupado;

    // Tela de votação
    private final JLabel lblCargo = new JLabel(" ");
    private final JLabel lblEtapa = new JLabel(" ");
    private final JPanel painelDigitos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private JLabel[] caixas = new JLabel[0];
    private final JLabel lblNome = new JLabel(" ");
    private final JLabel lblPartido = new JLabel(" ");
    private final JLabel lblVice = new JLabel(" ");
    private final JLabel lblAviso = new JLabel(" ");
    private int cargoExibido = -1;

    // Tela de resultado
    private final JTabbedPane abasResultado = new JTabbedPane();
    private final JLabel lblStatusResultado = new JLabel(" ");

    public TelaUrna(SistemaUrna sistema) {
        super("Urna Cidadã - Simulador Educativo");
        this.sistema = sistema;
        this.urna = sistema.getUrna();

        raiz.add(criarInicio(), "inicio");
        raiz.add(criarVotacao(), "votacao");
        raiz.add(criarFim(), "fim");
        raiz.add(criarResultado(), "resultado");

        setContentPane(raiz);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sistema.encerrar(); // fecha a conexão com o Firebase
            }
        });
        setSize(920, 580);
        setMinimumSize(new Dimension(840, 540));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // Construção das telas
    // ------------------------------------------------------------------

    private JPanel criarInicio() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);

        JPanel caixa = new JPanel();
        caixa.setLayout(new BoxLayout(caixa, BoxLayout.Y_AXIS));
        caixa.setOpaque(false);

        JLabel titulo = new JLabel("URNA CIDADÃ");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 40));
        JLabel sub = new JLabel("Simulador educativo de votação - candidatos fictícios");
        sub.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));

        JButton iniciar = botao("INICIAR VOTAÇÃO", VERDE, Color.WHITE, this::iniciarVotacao);
        iniciar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        iniciar.setMaximumSize(new Dimension(320, 56));

        JButton resultado = botao("Resultados (mesário)", new Color(0xDDDDDD), Color.BLACK, this::mostrarResultado);
        resultado.setMaximumSize(new Dimension(320, 40));

        // Avisa se os votos estão indo para a nuvem ou só para a memória
        JLabel armazenamento = new JLabel(sistema.isUsandoFirebase()
                ? "Votos gravados na nuvem (Firebase)"
                : "ATENÇÃO: modo memória - os votos NÃO serão salvos na nuvem");
        armazenamento.setFont(new Font(Font.SANS_SERIF, sistema.isUsandoFirebase() ? Font.PLAIN : Font.BOLD, 13));
        armazenamento.setForeground(sistema.isUsandoFirebase() ? new Color(0x555555) : new Color(0xB00020));

        for (JComponent c : new JComponent[]{titulo, sub, iniciar, resultado, armazenamento}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        caixa.add(titulo);
        caixa.add(Box.createVerticalStrut(8));
        caixa.add(sub);
        caixa.add(Box.createVerticalStrut(40));
        caixa.add(iniciar);
        caixa.add(Box.createVerticalStrut(14));
        caixa.add(resultado);
        caixa.add(Box.createVerticalStrut(30));
        caixa.add(armazenamento);
        p.add(caixa);
        return p;
    }

    private JPanel criarVotacao() {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.setBackground(new Color(0xCFCFCF));
        p.add(criarDisplay(), BorderLayout.CENTER);
        p.add(criarTeclado(), BorderLayout.EAST);
        configurarTeclasDoComputador(p);
        return p;
    }

    private JPanel criarDisplay() {
        JPanel d = new JPanel();
        d.setLayout(new BoxLayout(d, BoxLayout.Y_AXIS));
        d.setBackground(Color.WHITE);
        d.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0x888888), 3), new EmptyBorder(20, 24, 20, 24)));

        JLabel titulo = new JLabel("SEU VOTO PARA");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        lblCargo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        lblEtapa.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        lblEtapa.setForeground(new Color(0x666666));

        painelDigitos.setOpaque(false);

        lblNome.setFont(FONTE);
        lblPartido.setFont(FONTE);
        lblVice.setFont(FONTE);
        lblAviso.setFont(FONTE_NEGRITO);

        JLabel rodape = new JLabel("<html>Aperte a tecla:<br>"
                + "<b>VERDE</b> para CONFIRMAR este voto<br>"
                + "<b>LARANJA</b> para CORRIGIR</html>");
        rodape.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

        JComponent[] ordem = {titulo, lblCargo, lblEtapa, painelDigitos, lblNome, lblPartido, lblVice, lblAviso, rodape};
        for (JComponent c : ordem) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        d.add(titulo);
        d.add(Box.createVerticalStrut(4));
        d.add(lblCargo);
        d.add(lblEtapa);
        d.add(Box.createVerticalStrut(20));
        d.add(painelDigitos);
        d.add(Box.createVerticalStrut(20));
        d.add(lblNome);
        d.add(Box.createVerticalStrut(6));
        d.add(lblPartido);
        d.add(Box.createVerticalStrut(6));
        d.add(lblVice);
        d.add(Box.createVerticalStrut(14));
        d.add(lblAviso);
        d.add(Box.createVerticalGlue());
        d.add(rodape);
        return d;
    }

    private JPanel criarTeclado() {
        JPanel t = new JPanel(new GridLayout(5, 3, 8, 8));
        t.setBackground(TECLADO);
        t.setBorder(new EmptyBorder(14, 14, 14, 14));
        t.setPreferredSize(new Dimension(330, 420));

        for (int i = 1; i <= 9; i++) {
            t.add(botaoNumero(i));
        }
        t.add(new JLabel());
        t.add(botaoNumero(0));
        t.add(new JLabel());

        JButton branco = botao("BRANCO", Color.WHITE, Color.BLACK, this::aoApertarBranco);
        JButton corrige = botao("CORRIGE", LARANJA, Color.BLACK, this::aoApertarCorrige);
        JButton confirma = botao("CONFIRMA", VERDE, Color.BLACK, this::aoApertarConfirma);
        for (JButton b : new JButton[]{branco, corrige, confirma}) {
            b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            t.add(b);
        }
        return t;
    }

    private JButton botaoNumero(int n) {
        JButton b = botao(String.valueOf(n), new Color(0x1E, 0x1E, 0x1E), Color.WHITE, () -> aoDigitar(n));
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        return b;
    }

    private JPanel criarFim() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        JLabel fim = new JLabel("FIM");
        fim.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 120));
        JLabel votou = new JLabel("VOTOU");
        votou.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 28));
        fim.setAlignmentX(Component.CENTER_ALIGNMENT);
        votou.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel c = new JPanel();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setOpaque(false);
        c.add(fim);
        c.add(votou);
        p.add(c);
        return p;
    }

    private JPanel criarResultado() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.add(abasResultado, BorderLayout.CENTER);

        JButton zerar = botao("Zerar votos", new Color(0xB00020), Color.WHITE, this::zerarVotos);
        JButton atualizar = botao("Atualizar", new Color(0xDDDDDD), Color.BLACK, this::mostrarResultado);
        JButton voltar = botao("Voltar", new Color(0xDDDDDD), Color.BLACK, () -> cards.show(raiz, "inicio"));

        JPanel sul = new JPanel(new BorderLayout());
        sul.add(lblStatusResultado, BorderLayout.WEST);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(zerar);
        botoes.add(atualizar);
        botoes.add(voltar);
        sul.add(botoes, BorderLayout.EAST);
        p.add(sul, BorderLayout.SOUTH);
        return p;
    }

    // ------------------------------------------------------------------
    // Ações dos botões (repassam para a Urna e redesenham a tela)
    // ------------------------------------------------------------------

    private void iniciarVotacao() {
        urna.iniciarNovaVotacao();
        cargoExibido = -1;
        atualizarTela();
        cards.show(raiz, "votacao");
    }

    private void aoDigitar(int digito) {
        if (ocupado) {
            return;
        }
        urna.digitar(digito);
        atualizarTela();
    }

    private void aoApertarBranco() {
        if (ocupado) {
            return;
        }
        urna.votarEmBranco();
        atualizarTela();
    }

    private void aoApertarCorrige() {
        if (ocupado) {
            return;
        }
        urna.corrige();
        atualizarTela();
    }

    /** O último CONFIRMA grava no Firestore e pode demorar: roda fora da thread da interface. */
    private void aoApertarConfirma() {
        if (ocupado) {
            return;
        }
        ocupado = true;
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return urna.confirma();
            }

            @Override
            protected void done() {
                ocupado = false;
                try {
                    boolean confirmou = get();
                    if (!confirmou) {
                        Toolkit.getDefaultToolkit().beep(); // número incompleto
                    } else if (urna.isFinalizada()) {
                        mostrarFim();
                    } else {
                        atualizarTela(); // próximo cargo
                    }
                } catch (ExecutionException e) {
                    mostrarErro("Não foi possível gravar o voto. Verifique a internet e aperte CONFIRMA de novo "
                            + "(nada foi perdido).", e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void mostrarFim() {
        Toolkit.getDefaultToolkit().beep();
        cards.show(raiz, "fim");
        Timer t = new Timer(3000, e -> cards.show(raiz, "inicio"));
        t.setRepeats(false);
        t.start();
    }

    // ------------------------------------------------------------------
    // Desenho do estado atual da Urna
    // ------------------------------------------------------------------

    private void atualizarTela() {
        // Cargo e quantidade de caixinhas (só refaz quando o cargo muda)
        if (cargoExibido != urna.getNumeroDoCargoAtual()) {
            cargoExibido = urna.getNumeroDoCargoAtual();
            montarCaixas(urna.getQuantidadeDigitos());
        }
        lblCargo.setText(urna.getCargoAtual().getNome().toUpperCase());
        lblEtapa.setText("Cargo " + urna.getNumeroDoCargoAtual() + " de " + urna.getTotalDeCargos());

        String digitados = urna.getDigitosDigitados();
        for (int i = 0; i < caixas.length; i++) {
            caixas[i].setText(i < digitados.length() ? String.valueOf(digitados.charAt(i)) : "");
        }
        painelDigitos.setVisible(!urna.isVotoEmBranco());

        lblNome.setText(" ");
        lblPartido.setText(" ");
        lblVice.setText(" ");
        lblAviso.setText(" ");

        switch (urna.getSituacao()) {
            case CANDIDATO_ENCONTRADO -> {
                Candidato c = urna.getCandidatoSelecionado().orElseThrow();
                lblNome.setText("Nome: " + c.getNome());
                lblPartido.setText("Partido: " + c.getPartido());
                if (c instanceof CandidatoMajoritario m) {
                    lblVice.setText("Vice: " + m.getNomeVice());
                }
            }
            case NUMERO_NAO_CADASTRADO -> {
                lblNome.setText("NÚMERO ERRADO");
                lblAviso.setText("VOTO NULO");
            }
            case VOTO_BRANCO -> lblAviso.setText("VOTO EM BRANCO");
            default -> { /* AGUARDANDO_NUMERO, DIGITANDO: só as caixinhas */ }
        }
    }

    private void montarCaixas(int n) {
        painelDigitos.removeAll();
        caixas = new JLabel[n];
        for (int i = 0; i < n; i++) {
            JLabel l = new JLabel("", SwingConstants.CENTER);
            l.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
            l.setPreferredSize(new Dimension(46, 56));
            l.setBorder(new LineBorder(Color.BLACK, 2));
            caixas[i] = l;
            painelDigitos.add(l);
        }
        painelDigitos.revalidate();
        painelDigitos.repaint();
    }

    // ------------------------------------------------------------------
    // Resultado (mesário)
    // ------------------------------------------------------------------

    /** Lê os votos do banco (pode demorar), então roda em segundo plano. */
    private void mostrarResultado() {
        lblStatusResultado.setText("Carregando resultados...");
        cards.show(raiz, "resultado");
        new SwingWorker<List<ResultadoCargo>, Void>() {
            @Override
            protected List<ResultadoCargo> doInBackground() {
                return sistema.getApuracao().apurarTodos();
            }

            @Override
            protected void done() {
                try {
                    preencherResultado(get());
                    lblStatusResultado.setText(" ");
                } catch (ExecutionException e) {
                    lblStatusResultado.setText(" ");
                    mostrarErro("Não foi possível carregar os resultados.", e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void preencherResultado(List<ResultadoCargo> resultados) {
        abasResultado.removeAll();
        for (ResultadoCargo r : resultados) {
            int linhas = r.getVotosPorCandidato().size() + 3; // candidatos + brancos + nulos + total
            Object[][] dados = new Object[linhas][4];
            int i = 0;
            for (Map.Entry<Candidato, Integer> e : r.getVotosPorCandidato().entrySet()) {
                dados[i++] = new Object[]{e.getKey().getNumero(), e.getKey().getNome(),
                        e.getKey().getPartido(), e.getValue()};
            }
            dados[i++] = new Object[]{"", "Votos em branco", "", r.getBrancos()};
            dados[i++] = new Object[]{"", "Votos nulos", "", r.getNulos()};
            dados[i] = new Object[]{"", "TOTAL", "", r.getTotalVotos()};

            JTable tabela = new JTable(dados, new Object[]{"Número", "Candidato / Opção", "Partido", "Votos"});
            tabela.setRowHeight(28);
            tabela.setEnabled(false); // somente leitura
            abasResultado.addTab(r.getCargo().getNome(), new JScrollPane(tabela));
        }
    }

    private void zerarVotos() {
        int resp = JOptionPane.showConfirmDialog(this,
                "Apagar TODOS os votos gravados? Isso não pode ser desfeito.",
                "Zerar votos", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                sistema.zerarVotos();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    mostrarResultado();
                } catch (ExecutionException e) {
                    mostrarErro("Não foi possível zerar os votos.", e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------------
    // Utilitários
    // ------------------------------------------------------------------

    private void mostrarErro(String mensagem, Throwable causa) {
        String detalhe = (causa instanceof RepositorioException && causa.getMessage() != null)
                ? "\n\nDetalhe: " + causa.getMessage() : "";
        JOptionPane.showMessageDialog(this, mensagem + detalhe, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    /** O teclado do computador também funciona: 0-9, Enter (confirma), Backspace (corrige) e B (branco). */
    private void configurarTeclasDoComputador(JPanel p) {
        InputMap im = p.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = p.getActionMap();
        for (int i = 0; i <= 9; i++) {
            final int n = i;
            String nome = "digito" + i;
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_0 + i, 0), nome);
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0 + i, 0), nome);
            am.put(nome, acao(() -> aoDigitar(n)));
        }
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "confirma");
        am.put("confirma", acao(this::aoApertarConfirma));
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "corrige");
        am.put("corrige", acao(this::aoApertarCorrige));
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_B, 0), "branco");
        am.put("branco", acao(this::aoApertarBranco));
    }

    private static Action acao(Runnable r) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        };
    }

    private static JButton botao(String texto, Color fundo, Color letra, Runnable aoClicar) {
        JButton b = new JButton(texto);
        b.setBackground(fundo);
        b.setForeground(letra);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.addActionListener(e -> aoClicar.run());
        return b;
    }
}
