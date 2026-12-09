package com.mycompany.projetotocadordemusica;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

/**
 * Parte de interface do PlayIt, responsabilidade do Rafael.
 *
 * Esta classe monta somente a janela principal. A autenticacao e feita antes
 * dela, por TelaLogin. A leitura da biblioteca e a reproducao serao conectadas
 * quando as classes dos respectivos responsaveis estiverem integradas ao
 * projeto.
 */
public class JanelaPlayIt extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTree arvoreMusicas = new JTree(
            new DefaultMutableTreeNode("Selecione uma pasta")
    );
    private final JTextField campoBusca = new JTextField();
    private final JLabel labelPasta = new JLabel("Nenhuma pasta selecionada");
    private final JLabel labelQuantidade = new JLabel("0 faixas");
    private final JLabel labelMusicaAtual = new JLabel(
            "Nenhuma musica selecionada", SwingConstants.CENTER
    );
    private final JLabel labelFormato = new JLabel("Formato: -", SwingConstants.CENTER);
    private final JLabel labelStatus = new JLabel(
            "Selecione uma pasta para comecar", SwingConstants.CENTER
    );
    private final JLabel labelAudio = new JLabel(
            "Reproducao aguardando integracao", SwingConstants.CENTER
    );

    private final JButton botaoSelecionarPasta = new JButton("Selecionar pasta");
    private final JButton botaoAdicionar = new JButton("Adicionar musica");
    private final JButton botaoRenomear = new JButton("Renomear musica");
    private final JButton botaoAnterior = new JButton("Anterior");
    private final JButton botaoPlay = new JButton("Play");
    private final JButton botaoPause = new JButton("Pause");
    private final JButton botaoProxima = new JButton("Proxima");
    private final JCheckBox checkReproducaoAutomatica = new JCheckBox(
            "Reproducao automatica (5 segundos)"
    );

    private File pastaSelecionada;

    public JanelaPlayIt() {
        setTitle("PlayIt");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(820, 560));
        setSize(1020, 700);
        setLocationRelativeTo(null);

        montarInterface();
        configurarEventos();
        configurarAcoesAindaIndisponiveis();
    }

    private void montarInterface() {
        JPanel principal = new JPanel(new BorderLayout(12, 12));
        principal.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("PLAYIT");
        titulo.setFont(titulo.getFont().deriveFont(24f));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.add(titulo, BorderLayout.NORTH);
        topo.add(botaoSelecionarPasta, BorderLayout.WEST);
        topo.add(labelPasta, BorderLayout.CENTER);
        topo.add(labelQuantidade, BorderLayout.EAST);

        JPanel painelBiblioteca = new JPanel(new BorderLayout(6, 6));
        painelBiblioteca.setBorder(BorderFactory.createTitledBorder("Pastas e musicas"));
        campoBusca.setToolTipText(
                "A pesquisa sera ativada quando a biblioteca musical estiver integrada."
        );
        painelBiblioteca.add(campoBusca, BorderLayout.NORTH);
        arvoreMusicas.setRootVisible(true);
        arvoreMusicas.setShowsRootHandles(true);
        painelBiblioteca.add(new JScrollPane(arvoreMusicas), BorderLayout.CENTER);

        JPanel painelSelecao = new JPanel(new BorderLayout(6, 6));
        painelSelecao.setBorder(BorderFactory.createTitledBorder("Musica selecionada"));
        labelMusicaAtual.setFont(labelMusicaAtual.getFont().deriveFont(17f));

        JPanel detalhes = new JPanel(new BorderLayout(2, 2));
        detalhes.add(labelMusicaAtual, BorderLayout.CENTER);
        detalhes.add(labelFormato, BorderLayout.SOUTH);
        painelSelecao.add(detalhes, BorderLayout.CENTER);

        JPanel painelMensagens = new JPanel(new BorderLayout(4, 4));
        painelMensagens.add(labelStatus, BorderLayout.NORTH);
        painelMensagens.add(labelAudio, BorderLayout.SOUTH);
        painelSelecao.add(painelMensagens, BorderLayout.SOUTH);

        JPanel painelAcoesBiblioteca = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 4)
        );
        painelAcoesBiblioteca.add(botaoAdicionar);
        painelAcoesBiblioteca.add(botaoRenomear);

        JPanel painelControles = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 8, 4)
        );
        painelControles.add(botaoAnterior);
        painelControles.add(botaoPlay);
        painelControles.add(botaoPause);
        painelControles.add(botaoProxima);
        painelControles.add(checkReproducaoAutomatica);

        JPanel rodape = new JPanel(new BorderLayout(6, 6));
        rodape.add(painelSelecao, BorderLayout.CENTER);

        JPanel linhaInferior = new JPanel(new BorderLayout(6, 4));
        linhaInferior.add(painelAcoesBiblioteca, BorderLayout.WEST);
        linhaInferior.add(painelControles, BorderLayout.CENTER);
        rodape.add(linhaInferior, BorderLayout.SOUTH);

        principal.add(topo, BorderLayout.NORTH);
        principal.add(painelBiblioteca, BorderLayout.CENTER);
        principal.add(rodape, BorderLayout.SOUTH);
        setContentPane(principal);
    }

    private void configurarEventos() {
        botaoSelecionarPasta.addActionListener(e -> selecionarPasta());

        arvoreMusicas.addTreeSelectionListener(e -> {
            Object valor = arvoreMusicas.getLastSelectedPathComponent();

            // Forma compativel com versoes anteriores ao pattern matching do instanceof.
            if (valor instanceof DefaultMutableTreeNode) {
                DefaultMutableTreeNode no = (DefaultMutableTreeNode) valor;
                Object item = no.getUserObject();
                labelMusicaAtual.setText("Pasta: " + item);
                labelFormato.setText("Formato: -");
                labelStatus.setText(
                        "A listagem de musicas sera conectada quando a biblioteca estiver integrada."
                );
            }
        });

        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aplicarBusca();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aplicarBusca();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aplicarBusca();
            }
        });
    }

    private void configurarAcoesAindaIndisponiveis() {
        campoBusca.setEnabled(false);
        campoBusca.setToolTipText(
                "A pesquisa sera ativada quando a BibliotecaMusical do Vinicius for integrada."
        );

        botaoAdicionar.setEnabled(false);
        botaoAdicionar.setToolTipText(
                "Aguardando o metodo de adicao da biblioteca do Vinicius."
        );

        botaoRenomear.setEnabled(false);
        botaoRenomear.setToolTipText(
                "Aguardando o metodo de renomeacao da biblioteca do Vinicius."
        );

        botaoAnterior.setEnabled(false);
        botaoPlay.setEnabled(false);
        botaoPause.setEnabled(false);
        botaoProxima.setEnabled(false);
        checkReproducaoAutomatica.setEnabled(false);

        labelQuantidade.setText("Biblioteca nao conectada");
        labelAudio.setText(
                "Reproducao aguardando a integracao do tocador do Ramon."
        );
    }

    private void selecionarPasta() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Selecione a pasta que contem suas musicas");
        seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (pastaSelecionada != null) {
            seletor.setCurrentDirectory(pastaSelecionada);
        }

        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File escolhida = seletor.getSelectedFile();
        if (escolhida == null || !escolhida.isDirectory()) {
            mostrarErro("A pasta selecionada nao e valida.");
            return;
        }

        pastaSelecionada = escolhida;
        labelPasta.setText(pastaSelecionada.getAbsolutePath());
        labelQuantidade.setText("Aguardando biblioteca");
        labelMusicaAtual.setText("Nenhuma musica selecionada");
        labelFormato.setText("Formato: -");
        labelStatus.setText(
                "Pasta selecionada. A listagem sera conectada quando a biblioteca do Vinicius estiver integrada."
        );

        arvoreMusicas.setModel(
                new DefaultTreeModel(
                        new DefaultMutableTreeNode(pastaSelecionada.getName())
                )
        );

        campoBusca.setText("");
    }

    private void aplicarBusca() {
        // O campo permanece desativado ate a biblioteca ser integrada.
        // Limpar o campo nao deve sobrescrever a mensagem de status.
        if (!campoBusca.isEnabled()) {
            return;
        }

        labelStatus.setText(
                "A pesquisa sera ativada apos a integracao da BibliotecaMusical."
        );
    }

    private void mostrarErro(String mensagem) {
        labelStatus.setText("Ocorreu um problema. Consulte a mensagem.");
        JOptionPane.showMessageDialog(
                this,
                mensagem,
                "PlayIt",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
