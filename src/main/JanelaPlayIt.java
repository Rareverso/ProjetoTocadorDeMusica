package com.mycompany.projetotocadordemusica;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;

/**
 * Parte de interface do PlayIt, responsabilidade do Rafael.
 *
 * A leitura das musicas e feita por BibliotecaMusical, de responsabilidade do Vinicius.
 * A reproducao e a fila permanecem com as classes do Ramon e nao sao simuladas aqui.
 */
public class JanelaPlayIt extends JFrame {

    private static final long serialVersionUID = 1L;

    // Dependencia direta da classe entregue pelo Vinicius.
    private final BibliotecaMusical biblioteca = new BibliotecaMusical();

    private final JTree arvoreMusicas = new JTree(new DefaultMutableTreeNode("Selecione uma pasta"));
    private final JTextField campoBusca = new JTextField();
    private final JLabel labelPasta = new JLabel("Nenhuma pasta selecionada");
    private final JLabel labelQuantidade = new JLabel("0 faixas");
    private final JLabel labelMusicaAtual = new JLabel("Nenhuma musica selecionada", SwingConstants.CENTER);
    private final JLabel labelFormato = new JLabel("Formato: -", SwingConstants.CENTER);
    private final JLabel labelStatus = new JLabel("Selecione uma pasta para comecar", SwingConstants.CENTER);
    private final JLabel labelAudio = new JLabel("Reproducao aguardando as classes ativas do Ramon", SwingConstants.CENTER);

    private final JButton botaoSelecionarPasta = new JButton("Selecionar pasta");
    private final JButton botaoAdicionar = new JButton("Adicionar musica");
    private final JButton botaoRenomear = new JButton("Renomear musica");
    private final JButton botaoAnterior = new JButton("Anterior");
    private final JButton botaoPlay = new JButton("Play");
    private final JButton botaoPause = new JButton("Pause");
    private final JButton botaoProxima = new JButton("Proxima");
    private final JCheckBox checkReproducaoAutomatica = new JCheckBox("Reproducao automatica (5 segundos)");

    private File pastaSelecionada;
    private List<Musica> musicasCarregadas = List.of();
    private Musica musicaSelecionada;

    @SuppressWarnings("this-escape")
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
        campoBusca.setToolTipText("Pesquisa realizada por BibliotecaMusical.buscarPorNome()");
        painelBiblioteca.add(campoBusca, BorderLayout.NORTH);
        arvoreMusicas.setRootVisible(true);
        arvoreMusicas.setShowsRootHandles(true);
        arvoreMusicas.setCellRenderer(new RenderizadorArvore());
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

        JPanel painelAcoesBiblioteca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        painelAcoesBiblioteca.add(botaoAdicionar);
        painelAcoesBiblioteca.add(botaoRenomear);

        JPanel painelControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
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
            if (!(valor instanceof DefaultMutableTreeNode no)) {
                return;
            }

            Object item = no.getUserObject();
            if (item instanceof Musica musica) {
                musicaSelecionada = musica;
                labelMusicaAtual.setText(musica.getNome());
                labelFormato.setText("Formato: " + musica.getFormato());
                labelStatus.setText("Musica recebida da BibliotecaMusical.");
            } else {
                musicaSelecionada = null;
                labelMusicaAtual.setText("Pasta: " + item);
                labelFormato.setText("Formato: -");
                labelStatus.setText("Selecione uma musica.");
            }
        });

        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarBusca(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarBusca(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarBusca(); }
        });
    }

    private void configurarAcoesAindaIndisponiveis() {
        // A branch do Vinicius nao publica metodos para adicionar ou renomear arquivos de musica.
        botaoAdicionar.setEnabled(false);
        botaoAdicionar.setToolTipText("Aguardando metodo proprio da BibliotecaMusical para adicionar musica.");
        botaoRenomear.setEnabled(false);
        botaoRenomear.setToolTipText("Aguardando metodo proprio para renomear arquivo de musica.");

        // Tocador.java e ListaReproducao.java da branch consultada do Ramon estao comentados.
        // Os controles ficam visiveis, mas nao executam simulacoes nem outro reprodutor.
        botaoAnterior.setEnabled(false);
        botaoPlay.setEnabled(false);
        botaoPause.setEnabled(false);
        botaoProxima.setEnabled(false);
        checkReproducaoAutomatica.setEnabled(false);
        labelAudio.setText("Audio indisponivel ate a publicacao das classes ativas do Ramon.");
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

        try {
            pastaSelecionada = escolhida;

            // Todas as operacoes de leitura passam pela biblioteca do Vinicius.
            biblioteca.carregarPasta(pastaSelecionada.getAbsolutePath());
            biblioteca.listarMusicas();
            musicasCarregadas = biblioteca.getMusicas();
            int quantidade = biblioteca.quantidadeMusicas();

            labelPasta.setText(pastaSelecionada.getAbsolutePath());
            labelQuantidade.setText(quantidade + " faixas");
            campoBusca.setText("");
            limparSelecao();
            reconstruirArvore(musicasCarregadas);
            labelStatus.setText("Biblioteca carregada. A ordenacao segue a lista devolvida pelo Vinicius.");
        } catch (RuntimeException ex) {
            mostrarErro("A BibliotecaMusical nao conseguiu carregar a pasta: " + ex.getMessage());
        }
    }

    private void aplicarBusca() {
        if (pastaSelecionada == null) {
            return;
        }

        try {
            String termo = campoBusca.getText().trim();
            List<Musica> resultado = termo.isEmpty()
                    ? biblioteca.getMusicas()
                    : biblioteca.buscarPorNome(termo);

            reconstruirArvore(resultado);
            labelQuantidade.setText(resultado.size() + " / " + musicasCarregadas.size() + " faixas");
            limparSelecao();
        } catch (RuntimeException ex) {
            mostrarErro("Nao foi possivel pesquisar na biblioteca: " + ex.getMessage());
        }
    }

    /**
     * Monta somente a apresentacao em arvore usando os caminhos das musicas recebidas.
     * Nao procura arquivos, nao filtra extensoes e nao percorre o disco.
     */
    private void reconstruirArvore(List<Musica> musicas) {
        DefaultMutableTreeNode raiz = new DefaultMutableTreeNode(pastaSelecionada.getName());
        Map<Path, DefaultMutableTreeNode> pastasVisiveis = new HashMap<>();
        Path caminhoRaiz = pastaSelecionada.toPath().toAbsolutePath().normalize();

        for (Musica musica : musicas) {
            Path caminhoMusica;
            try {
                caminhoMusica = Paths.get(musica.getCaminho()).toAbsolutePath().normalize();
            } catch (RuntimeException ex) {
                continue;
            }

            Path pastaDaMusica = caminhoMusica.getParent();
            DefaultMutableTreeNode pai = raiz;

            if (pastaDaMusica != null && pastaDaMusica.startsWith(caminhoRaiz)) {
                Path caminhoParcial = caminhoRaiz;
                Path relativa = caminhoRaiz.relativize(pastaDaMusica);

                for (Path parte : relativa) {
                    caminhoParcial = caminhoParcial.resolve(parte);
                    DefaultMutableTreeNode noPasta = pastasVisiveis.get(caminhoParcial);
                    if (noPasta == null) {
                        noPasta = new DefaultMutableTreeNode(parte.toString());
                        pastasVisiveis.put(caminhoParcial, noPasta);
                        pai.add(noPasta);
                    }
                    pai = noPasta;
                }
            }

            pai.add(new DefaultMutableTreeNode(musica));
        }

        arvoreMusicas.setModel(new DefaultTreeModel(raiz));
        for (int linha = 0; linha < arvoreMusicas.getRowCount(); linha++) {
            arvoreMusicas.expandRow(linha);
        }
    }

    private void limparSelecao() {
        musicaSelecionada = null;
        labelMusicaAtual.setText("Nenhuma musica selecionada");
        labelFormato.setText("Formato: -");
    }

    private void mostrarErro(String mensagem) {
        labelStatus.setText("Ocorreu um problema. Consulte a mensagem.");
        JOptionPane.showMessageDialog(this, mensagem, "PlayIt", JOptionPane.WARNING_MESSAGE);
    }

    private static final class RenderizadorArvore extends DefaultTreeCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public java.awt.Component getTreeCellRendererComponent(JTree tree, Object value,
                boolean selecionado, boolean expandido, boolean folha, int linha, boolean foco) {
            super.getTreeCellRendererComponent(tree, value, selecionado, expandido, folha, linha, foco);
            if (value instanceof DefaultMutableTreeNode no) {
                Object item = no.getUserObject();
                if (item instanceof Musica musica) {
                    setText("♪ " + musica.getNome());
                } else {
                    setText("📁 " + item);
                }
            }
            return this;
        }
    }
}
