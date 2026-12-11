package com.exemplo;

import com.exemplo.ListaReproducao;
import com.exemplo.Musica;
import com.exemplo.ServicoBancoMusica;
import com.exemplo.Tocador;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.nio.file.Files;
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
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.util.concurrent.ExecutionException;

/**
 * Janela principal do PlayIt. A interface usa o Tocador e a ListaReproducao
 * do Ramon; esta classe apenas conecta os eventos e apresenta as informacoes.
 */
public class JanelaPlayIt extends JFrame {

    private static final long serialVersionUID = 1L;

    private final ListaReproducao listaReproducao = new ListaReproducao();
    private final Tocador tocador = new Tocador(listaReproducao);
    private final ServicoBancoMusica servicoBancoMusica;

    private SwingWorker<Void, Void> tarefaSalvamentoBanco;

    private final List<File> arquivosMusicais = new ArrayList<>();
    private final Map<String, Integer> indicesPorCaminho = new HashMap<>();

    private final JTree arvoreMusicas = new JTree(
            new DefaultMutableTreeNode("Selecione uma pasta"));
    private final JTextField campoBusca = new JTextField();
    private final JLabel labelPasta = new JLabel("Nenhuma pasta selecionada");
    private final JLabel labelQuantidade = new JLabel("0 faixas");
    private final JLabel labelMusicaAtual = new JLabel(
            "Nenhuma musica selecionada", SwingConstants.CENTER);
    private final JLabel labelFormato = new JLabel("Formato: -", SwingConstants.CENTER);
    private final JLabel labelStatus = new JLabel(
            "Selecione uma pasta para comecar", SwingConstants.CENTER);
    private final JLabel labelAudio = new JLabel(
            "Tocador do Ramon conectado", SwingConstants.CENTER);

    private final JButton botaoSelecionarPasta = new JButton("Selecionar pasta");
    private final JButton botaoAdicionar = new JButton("Adicionar musica");
    private final JButton botaoRenomear = new JButton("Renomear musica");
    private final JButton botaoAnterior = new JButton("Anterior");
    private final JButton botaoPlay = new JButton("Play");
    private final JButton botaoPause = new JButton("Pause");
    private final JButton botaoProxima = new JButton("Proxima");
    private final JCheckBox checkReproducaoAutomatica = new JCheckBox(
            "Reproducao automatica (5 segundos)");

    private final Timer atualizadorInterface = new Timer(
            350, e -> atualizarFaixaAtual());

    private File pastaSelecionada;

    public JanelaPlayIt(ServicoBancoMusica servicoBancoMusica) {
        if (servicoBancoMusica == null) {
            throw new IllegalArgumentException("O servico do banco de musicas nao foi informado.");
        }
        this.servicoBancoMusica = servicoBancoMusica;

        setTitle("PlayIt");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(820, 560));
        setSize(1020, 700);
        setLocationRelativeTo(null);

        montarInterface();
        configurarEventos();
        configurarAcoesDaBiblioteca();
        configurarEncerramento();
        tocador.setReproducaoAutomatica(checkReproducaoAutomatica.isSelected());

        // Abre a biblioteca padrao automaticamente ao iniciar o PlayIt.
        carregarPastaPadrao();

        atualizadorInterface.start();
    }

    /**
     * Seleciona automaticamente a pasta MusicasPlayIt que fica na pasta do usuario.
     * Caso ela ainda nao exista, cria a pasta antes de carregar a biblioteca.
     */
    private void carregarPastaPadrao() {
        File pastaPadrao = new File(
                System.getProperty("user.home"), "MusicasPlayIt");

        try {
            Files.createDirectories(pastaPadrao.toPath());

            pastaSelecionada = pastaPadrao;
            carregarMusicasDaPasta(pastaSelecionada);

            if (arquivosMusicais.isEmpty()) {
                labelStatus.setText(
                        "Pasta MusicasPlayIt aberta. Nenhum MP3 ou WAV encontrado.");
            } else {
                labelStatus.setText(
                        "Pasta MusicasPlayIt carregada automaticamente.");
            }
        } catch (java.io.IOException ex) {
            labelStatus.setText("Nao foi possivel abrir a pasta padrao de musicas.");
            mostrarErro("Nao foi possivel criar ou acessar a pasta MusicasPlayIt: "
                    + ex.getMessage());
        }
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
                "A pesquisa sera ativada quando a biblioteca musical estiver integrada.");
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
                new FlowLayout(FlowLayout.LEFT, 8, 4));
        painelAcoesBiblioteca.add(botaoAdicionar);
        painelAcoesBiblioteca.add(botaoRenomear);

        JPanel painelControles = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 8, 4));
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
        botaoPlay.addActionListener(e -> reproduzir());
        botaoPause.addActionListener(e -> pausar());
        botaoProxima.addActionListener(e -> tocarProxima());
        botaoAnterior.addActionListener(e -> tocarAnterior());

        checkReproducaoAutomatica.addActionListener(e ->
                tocador.setReproducaoAutomatica(checkReproducaoAutomatica.isSelected()));

        arvoreMusicas.addTreeSelectionListener(e -> {
            Object valor = arvoreMusicas.getLastSelectedPathComponent();
            if (!(valor instanceof DefaultMutableTreeNode)) {
                return;
            }

            DefaultMutableTreeNode no = (DefaultMutableTreeNode) valor;
            Object item = no.getUserObject();

            if (item instanceof File) {
                File arquivo = (File) item;
                Integer indice = indicesPorCaminho.get(arquivo.getAbsolutePath());
                if (indice != null) {
                    listaReproducao.setIndiceAtual(indice);
                    exibirArquivoSelecionado(arquivo);
                    labelStatus.setText("Faixa selecionada. Pressione Play para reproduzir.");
                }
            } else {
                labelMusicaAtual.setText("Pasta: " + item);
                labelFormato.setText("Formato: -");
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

    private void configurarAcoesDaBiblioteca() {
        campoBusca.setEnabled(false);
        campoBusca.setToolTipText(
                "A pesquisa depende da integracao da BibliotecaMusical do Vinicius.");

        botaoAdicionar.setEnabled(false);
        botaoAdicionar.setToolTipText(
                "Aguardando o metodo de adicao da biblioteca do Vinicius.");

        botaoRenomear.setEnabled(false);
        botaoRenomear.setToolTipText(
                "Aguardando o metodo de renomeacao da biblioteca do Vinicius.");

        atualizarEstadoDosControles();
    }

    private void configurarEncerramento() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                atualizadorInterface.stop();
                if (tarefaSalvamentoBanco != null && !tarefaSalvamentoBanco.isDone()) {
                    tarefaSalvamentoBanco.cancel(true);
                }
                tocador.fechar();
            }
        });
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
        carregarMusicasDaPasta(pastaSelecionada);
    }

    private void carregarMusicasDaPasta(File pasta) {
        tocador.fechar();
        arquivosMusicais.clear();
        indicesPorCaminho.clear();

        DefaultMutableTreeNode raiz = new DefaultMutableTreeNode(pasta.getName());
        adicionarConteudoDaPasta(pasta, raiz);

        arquivosMusicais.sort(Comparator
                .comparing(File::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(File::getAbsolutePath, String.CASE_INSENSITIVE_ORDER));

        List<Musica> musicas = new ArrayList<>();
        for (int i = 0; i < arquivosMusicais.size(); i++) {
            File arquivo = arquivosMusicais.get(i);
            String caminho = arquivo.getAbsolutePath();
            String formato = obterFormato(arquivo);

            musicas.add(new Musica(arquivo.getName(), caminho, formato));
            indicesPorCaminho.put(caminho, i);
        }

        // A lista do Ramon recebe as faixas encontradas; a reproducao continua sendo dele.
        listaReproducao.definirMusicas(musicas);
        arvoreMusicas.setModel(new DefaultTreeModel(raiz));
        labelPasta.setText(pasta.getAbsolutePath());
        labelQuantidade.setText(arquivosMusicais.size() + " faixas");
        labelMusicaAtual.setText("Nenhuma musica selecionada");
        labelFormato.setText("Formato: -");

        if (arquivosMusicais.isEmpty()) {
            labelStatus.setText("Nenhum arquivo MP3 ou WAV encontrado nesta pasta.");
            labelAudio.setText("Aguardando uma pasta com musicas compativeis");
        } else {
            listaReproducao.setIndiceAtual(0);
            exibirArquivoSelecionado(arquivosMusicais.get(0));
            labelStatus.setText("Biblioteca carregada. Escolha uma faixa ou pressione Play.");
            labelAudio.setText("Reproducao conectada ao Tocador do Ramon");
        }

        atualizarEstadoDosControles();

        // A janela apenas chama o metodo existente do Ramon para cada arquivo.
        // A leitura dos bytes e a gravacao ficam dentro de ServicoBancoMusica.
        salvarMusicasNoBanco(new ArrayList<>(arquivosMusicais));
    }

    private void salvarMusicasNoBanco(List<File> arquivos) {
        if (arquivos.isEmpty()) {
            return;
        }

        // Se outra pasta foi escolhida, interrompe a sincronizacao anterior.
        if (tarefaSalvamentoBanco != null && !tarefaSalvamentoBanco.isDone()) {
            tarefaSalvamentoBanco.cancel(true);
        }

        List<File> copiaArquivos = new ArrayList<>(arquivos);
        labelStatus.setText("Sincronizando " + copiaArquivos.size()
                + " faixa(s) com o banco de dados...");

        tarefaSalvamentoBanco = new SwingWorker<Void, Void>() {
            private int processadas;
            private int falhas;

            @Override
            protected Void doInBackground() {
                for (File arquivo : copiaArquivos) {
                    if (isCancelled()) {
                        break;
                    }

                    // Chama o metodo da branch do Ramon; nao le o conteudo do audio aqui.
                    if (servicoBancoMusica.salvarNoBanco(arquivo)) {
                        processadas++;
                    } else {
                        falhas++;
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }

                try {
                    get();
                    if (falhas == 0) {
                        labelStatus.setText("Envio ao banco concluido: " + processadas
                                + " faixa(s) processadas.");
                    } else {
                        labelStatus.setText("Envio ao banco concluido com " + falhas
                                + " erro(s). " + processadas + " faixa(s) processadas.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    labelStatus.setText("A sincronizacao com o banco foi interrompida.");
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause() == null ? ex : ex.getCause();
                    labelStatus.setText("Nao foi possivel concluir a sincronizacao com o banco.");
                    JOptionPane.showMessageDialog(
                            JanelaPlayIt.this,
                            "Erro ao chamar o servico do banco: " + causa.getMessage(),
                            "Banco de musicas",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        };

        tarefaSalvamentoBanco.execute();
    }

    private void adicionarConteudoDaPasta(
            File pasta, DefaultMutableTreeNode noPasta) {
        File[] itens = pasta.listFiles();
        if (itens == null) {
            return;
        }

        Arrays.sort(itens, Comparator.comparing(
                File::getName, String.CASE_INSENSITIVE_ORDER));

        for (File item : itens) {
            if (item.isDirectory() && !Files.isSymbolicLink(item.toPath())) {
                DefaultMutableTreeNode noSubpasta =
                        new DefaultMutableTreeNode(item.getName());
                noPasta.add(noSubpasta);
                adicionarConteudoDaPasta(item, noSubpasta);
            } else if (item.isFile() && formatoCompativel(item)) {
                noPasta.add(new DefaultMutableTreeNode(item));
                arquivosMusicais.add(item);
            }
        }
    }

    private boolean formatoCompativel(File arquivo) {
        String formato = obterFormato(arquivo);
        return formato.equals("mp3") || formato.equals("wav");
    }

    private String obterFormato(File arquivo) {
        String nome = arquivo.getName();
        int ponto = nome.lastIndexOf('.');
        if (ponto < 0 || ponto == nome.length() - 1) {
            return "";
        }
        return nome.substring(ponto + 1).toLowerCase(Locale.ROOT);
    }

    private void reproduzir() {
        if (listaReproducao.estaVazia()) {
            mostrarErro("Selecione uma pasta que contenha arquivos MP3 ou WAV.");
            return;
        }

        try {
            tocador.play();
            atualizarFaixaAtual();
            labelAudio.setText("Reproducao iniciada");
        } catch (RuntimeException ex) {
            mostrarErro("Nao foi possivel reproduzir a faixa: " + ex.getMessage());
        }
    }

    private void pausar() {
        if (listaReproducao.estaVazia()) {
            return;
        }
        tocador.pause();
        labelAudio.setText("Reproducao pausada");
    }

    private void tocarProxima() {
        if (listaReproducao.estaVazia()) {
            return;
        }
        tocador.tocarProximaAgora();
        atualizarFaixaAtual();
        labelAudio.setText("Proxima faixa");
    }

    private void tocarAnterior() {
        if (listaReproducao.estaVazia()) {
            return;
        }
        tocador.tocarAnteriorAgora();
        atualizarFaixaAtual();
        labelAudio.setText("Faixa anterior");
    }

    private void atualizarFaixaAtual() {
        if (listaReproducao.estaVazia()) {
            return;
        }

        int indice = listaReproducao.getIndiceAtual();
        if (indice >= 0 && indice < arquivosMusicais.size()) {
            exibirArquivoSelecionado(arquivosMusicais.get(indice));
        }
    }

    private void exibirArquivoSelecionado(File arquivo) {
        String nome = arquivo.getName();
        int ponto = nome.lastIndexOf('.');
        if (ponto > 0) {
            nome = nome.substring(0, ponto);
        }

        labelMusicaAtual.setText(nome);
        labelFormato.setText("Formato: " + obterFormato(arquivo).toUpperCase(Locale.ROOT));
    }

    private void atualizarEstadoDosControles() {
        boolean temMusicas = !listaReproducao.estaVazia();
        botaoAnterior.setEnabled(temMusicas);
        botaoPlay.setEnabled(temMusicas);
        botaoPause.setEnabled(temMusicas);
        botaoProxima.setEnabled(temMusicas);
        checkReproducaoAutomatica.setEnabled(temMusicas);
    }

    private void aplicarBusca() {
        if (!campoBusca.isEnabled()) {
            return;
        }
        labelStatus.setText(
                "A pesquisa sera ativada apos a integracao da BibliotecaMusical.");
    }

    private void mostrarErro(String mensagem) {
        labelStatus.setText("Ocorreu um problema. Consulte a mensagem.");
        JOptionPane.showMessageDialog(
                this, mensagem, "PlayIt", JOptionPane.WARNING_MESSAGE);
    }
}