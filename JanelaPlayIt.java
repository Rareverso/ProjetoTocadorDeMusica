package com.mycompany.projetotocadordemusica;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Janela principal do PlayIt. Swing puro, com layout adaptável a Windows e Linux. */
public class JanelaPlayIt extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color VERMELHO = new Color(190, 39, 66);
    private static final Color FUNDO_ESCURO = new Color(13, 15, 20);
    private static final Color CARTAO_ESCURO = new Color(22, 25, 32);
    private static final Color LISTA_ESCURO = new Color(30, 34, 43);
    private static final Color TEXTO_ESCURO = new Color(246, 247, 250);
    private static final Color TEXTO_SECUNDARIO_ESCURO = new Color(169, 177, 190);
    private static final Color BORDA_ESCURO = new Color(48, 54, 66);
    private static final Color FUNDO_CLARO = new Color(241, 243, 247);
    private static final Color CARTAO_CLARO = Color.WHITE;
    private static final Color LISTA_CLARO = new Color(247, 248, 251);
    private static final Color TEXTO_CLARO = new Color(30, 34, 43);
    private static final Color TEXTO_SECUNDARIO_CLARO = new Color(99, 107, 121);
    private static final Color BORDA_CLARO = new Color(220, 224, 232);

    private final DefaultListModel<File> modelo = new DefaultListModel<>();
    private final List<File> biblioteca = new ArrayList<>();
    private final Properties capas = new Properties();

    private final File pastaMusicas;
    private final File pastaDados;
    private final File pastaCapas;
    private final File arquivoCapas;

    private JList<File> lista;
    private JTextField busca;
    private JLabel tituloFaixa;
    private JLabel status;
    private JLabel capa;
    private JLabel contador;
    private JButton botaoPlay;
    private JButton botaoTema;
    private JButton botaoCapa;
    private JPanel cartaoCapa;
    private JPanel cartaoBiblioteca;
    private JPanel cartaoRodape;
    private JSplitPane divisoria;

    private boolean temaEscuro = true;
    private boolean reproduzindo = false;
    private final float escalaUi;
    private final ListaReproducao filaAudio = new ListaReproducao();
    private final Tocador tocador = new Tocador(filaAudio);
    private File arquivoSelecionadoNoTocador;
    private ImageIcon capaPadrao;
    private ImageIcon capaAtual;

    public JanelaPlayIt() {
        super("PlayIt");
        escalaUi = calcularEscalaUi();
        pastaMusicas = new File(System.getProperty("user.home"), "MusicasPlayIt");
        pastaDados = obterPastaDados();
        pastaCapas = new File(pastaDados, "CapaMusicaPlayIt");
        arquivoCapas = new File(pastaCapas, "capas.properties");

        prepararPastas();
        carregarPreferenciasDeCapas();
        carregarBiblioteca();
        tocador.setAoOcorrerErro(mensagem -> SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(this, mensagem, "Erro de reprodução", JOptionPane.ERROR_MESSAGE)));
        tocador.setAoTerminar(musica -> {
            if (lista != null && biblioteca.size() > 1) mudarFaixa(1);
            else fecharAudio();
        });
        construirInterface();
        aplicarTema();
        configurarEventos();
        configurarIcone();

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Dimension inicial = calcularTamanhoInicial();
        setMinimumSize(new Dimension(Math.min(850, inicial.width), Math.min(560, inicial.height)));
        setSize(inicial);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { fecharAudio(); }
        });
    }

    private File obterPastaDados() {
        String sistema = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String home = System.getProperty("user.home");
        if (sistema.contains("win")) {
            String[] nomes = {"OneDrive", "OneDriveConsumer", "OneDriveCommercial"};
            for (String nome : nomes) {
                String caminho = System.getenv(nome);
                if (caminho != null && !caminho.isBlank()) {
                    File raiz = new File(caminho);
                    if (new File(raiz, "CapaMusicaPlayIt").exists()) return raiz;
                }
            }
            File legado = new File(home, "OneDrive");
            if (legado.isDirectory()) return legado;
            String appData = System.getenv("APPDATA");
            return appData == null || appData.isBlank()
                    ? new File(home, "AppData/Roaming/PlayIt") : new File(appData, "PlayIt");
        }
        if (sistema.contains("mac")) {
            return new File(home, "Library/Application Support/PlayIt");
        }
        String xdg = System.getenv("XDG_DATA_HOME");
        File base = xdg == null || xdg.isBlank()
                ? new File(home, ".local/share") : new File(xdg);
        return new File(base, "PlayIt");
    }

    private Dimension calcularTamanhoInicial() {
        try {
            Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            int largura = Math.max(850, (int) (area.width * 0.94));
            int altura = Math.max(560, (int) (area.height * 0.94));
            return new Dimension(Math.min(largura, area.width), Math.min(altura, area.height));
        } catch (HeadlessException ex) {
            return new Dimension(1280, 800);
        }
    }

    private void prepararPastas() {
        try {
            Files.createDirectories(pastaMusicas.toPath());
            Files.createDirectories(pastaCapas.toPath());
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível preparar as pastas do PlayIt.", ex);
        }
    }

    private void carregarBiblioteca() {
        File[] arquivos = pastaMusicas.listFiles(File::isFile);
        if (arquivos == null) return;
        for (File arquivo : arquivos) {
            if (ehFormatoAceito(arquivo)) biblioteca.add(arquivo);
        }
        ordenarBiblioteca();
        sincronizarFilaAudio();
        atualizarModelo("");
    }

    private void sincronizarFilaAudio() {
        List<Musica> musicas = new ArrayList<>();
        for (File arquivo : biblioteca) {
            String nome = arquivo.getName();
            int ponto = nome.lastIndexOf('.');
            String formato = ponto >= 0 ? nome.substring(ponto + 1).toLowerCase(Locale.ROOT) : "";
            musicas.add(new Musica(nome, arquivo.getAbsolutePath(), formato));
        }
        filaAudio.definirMusicas(musicas);
        if (lista != null && lista.getSelectedValue() != null) {
            int indice = biblioteca.indexOf(lista.getSelectedValue());
            if (indice >= 0) filaAudio.setIndiceAtual(indice);
        }
    }

    private boolean ehFormatoAceito(File arquivo) {
        if (arquivo == null || !arquivo.isFile()) return false;
        String nome = arquivo.getName().toLowerCase(Locale.ROOT);
        return nome.endsWith(".wav") || nome.endsWith(".mp3");
    }

    private void ordenarBiblioteca() {
        biblioteca.sort(Comparator.comparing(f -> f.getName().toLowerCase(Locale.ROOT)));
    }

    private void construirInterface() {
        setLayout(new BorderLayout(18, 18));
        JPanel raiz = new JPanel(new BorderLayout(18, 18));
        raiz.setOpaque(true);
        raiz.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));
        setContentPane(raiz);

        tituloFaixa = new JLabel("Nenhuma música selecionada", SwingConstants.CENTER);
        tituloFaixa.setFont(fonte(Font.BOLD, 18));
        status = new JLabel("ESCOLHA UMA FAIXA PARA COMEÇAR", SwingConstants.CENTER);
        status.setFont(fonte(Font.BOLD, 10));
        contador = new JLabel("0 faixas");
        botaoTema = criarBotao("Tema claro");

        JPanel cabecalho = new JPanel(new BorderLayout(18, 0));
        cabecalho.setOpaque(false);
        JPanel marca = new JPanel(new GridLayout(0, 1, 0, 3));
        marca.setOpaque(false);
        JLabel titulo = new JLabel("PLAYIT");
        titulo.setFont(fonte(Font.BOLD, 26));
        JLabel subtitulo = new JLabel("SUA BIBLIOTECA MUSICAL");
        subtitulo.setFont(fonte(Font.PLAIN, 10));
        subtitulo.putClientProperty("secundario", true);
        marca.add(titulo);
        marca.add(subtitulo);
        JPanel faixa = new JPanel(new GridLayout(0, 1, 0, 4));
        faixa.setOpaque(false);
        faixa.add(status);
        faixa.add(tituloFaixa);
        JPanel acoesTopo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoesTopo.setOpaque(false);
        acoesTopo.add(contador);
        acoesTopo.add(botaoTema);
        cabecalho.add(marca, BorderLayout.WEST);
        cabecalho.add(faixa, BorderLayout.CENTER);
        cabecalho.add(acoesTopo, BorderLayout.EAST);

        cartaoCapa = criarCartao(new BorderLayout(0, 14));
        cartaoCapa.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel rotuloCapa = new JLabel("TOCANDO AGORA", SwingConstants.CENTER);
        rotuloCapa.setFont(fonte(Font.BOLD, 12));
        rotuloCapa.putClientProperty("secundario", true);
        capa = new JLabel("PLAYIT", SwingConstants.CENTER);
        capa.setFont(fonte(Font.BOLD, 25));
        capa.setPreferredSize(new Dimension(360, 360));
        botaoCapa = criarBotao("Escolher capa");
        botaoCapa.setEnabled(false);
        cartaoCapa.add(rotuloCapa, BorderLayout.NORTH);
        cartaoCapa.add(capa, BorderLayout.CENTER);
        cartaoCapa.add(botaoCapa, BorderLayout.SOUTH);
        capaPadrao = criarCapaPadrao();
        capaAtual = capaPadrao;

        JPanel painelLista = criarCartao(new BorderLayout(0, 14));
        cartaoBiblioteca = painelLista;
        painelLista.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JPanel topoLista = new JPanel(new BorderLayout(8, 10));
        topoLista.setOpaque(false);
        JLabel tituloLista = new JLabel("SUA BIBLIOTECA");
        tituloLista.setFont(fonte(Font.BOLD, 15));
        JPanel campoBusca = new JPanel(new BorderLayout(10, 0));
        campoBusca.setOpaque(false);
        busca = new JTextField();
        busca.setFont(fonte(Font.PLAIN, 15));
        busca.setPreferredSize(new Dimension(120, 44));
        busca.putClientProperty("playit-busca", true);
        JButton limpar = criarBotao("Limpar");
        campoBusca.add(new JLabel("Pesquisar"), BorderLayout.WEST);
        campoBusca.add(busca, BorderLayout.CENTER);
        campoBusca.add(limpar, BorderLayout.EAST);
        topoLista.add(tituloLista, BorderLayout.NORTH);
        topoLista.add(campoBusca, BorderLayout.CENTER);
        lista = new JList<>(modelo);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFixedCellHeight(48);
        lista.setFont(fonte(Font.PLAIN, 14));
        lista.setCellRenderer(new RenderizadorMusicas());
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getVerticalScrollBar().setUnitIncrement(18);
        painelLista.add(topoLista, BorderLayout.NORTH);
        painelLista.add(rolagem, BorderLayout.CENTER);

        divisoria = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cartaoCapa, painelLista);
        divisoria.setResizeWeight(0.40);
        divisoria.setContinuousLayout(true);
        divisoria.setDividerSize(10);
        divisoria.setBorder(BorderFactory.createEmptyBorder());
        divisoria.setOpaque(false);
        divisoria.setBackground(FUNDO_ESCURO);

        cartaoRodape = criarCartao(new BorderLayout(14, 0));
        JPanel rodape = cartaoRodape;
        rodape.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel info = new JLabel("CONTROLES  |  Sua música, no seu ritmo");
        info.setFont(fonte(Font.BOLD, 10));
        info.putClientProperty("secundario", true);
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 9, 0));
        controles.setOpaque(false);
        JButton anterior = criarBotao("Anterior");
        botaoPlay = criarBotao("Reproduzir");
        botaoPlay.setBackground(VERMELHO);
        botaoPlay.setForeground(Color.WHITE);
        JButton proxima = criarBotao("Próxima");
        JButton adicionar = criarBotao("Adicionar músicas");
        controles.add(anterior);
        controles.add(botaoPlay);
        controles.add(proxima);
        controles.add(adicionar);
        rodape.add(info, BorderLayout.WEST);
        rodape.add(controles, BorderLayout.CENTER);
        JLabel assinatura = new JLabel("PLAYIT");
        assinatura.setFont(fonte(Font.BOLD, 10));
        assinatura.putClientProperty("secundario", true);
        rodape.add(assinatura, BorderLayout.EAST);

        raiz.add(cabecalho, BorderLayout.NORTH);
        raiz.add(divisoria, BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);

        contador.setText(biblioteca.size() + (biblioteca.size() == 1 ? " faixa" : " faixas"));
        limpar.addActionListener(e -> busca.setText(""));
        adicionar.addActionListener(e -> adicionarMusicas());
        botaoCapa.addActionListener(e -> escolherCapa());
        botaoTema.addActionListener(e -> alternarTema());
        anterior.addActionListener(e -> mudarFaixa(-1));
        proxima.addActionListener(e -> mudarFaixa(1));
        botaoPlay.addActionListener(e -> alternarReproducao());
    }

    private JPanel criarCartao(java.awt.LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setBorder(BorderFactory.createLineBorder(BORDA_ESCURO, 1, true));
        return painel;
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(fonte(Font.BOLD, 13));
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        botao.setOpaque(true);
        return botao;
    }

    private Font fonte(int estilo, int tamanho) {
        return new Font(Font.SANS_SERIF, estilo, Math.max(10, Math.round(tamanho * escalaUi)));
    }

    /** Escala textos em monitores grandes quando o ambiente não aplica HiDPI automaticamente. */
    private float calcularEscalaUi() {
        try {
            double escalaDispositivo = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration()
                    .getDefaultTransform().getScaleX();
            // O Java ja escala coordenadas e fontes quando o transform do monitor e HiDPI.
            // Nao multiplicamos a fonte novamente para evitar texto exageradamente grande.
            if (escalaDispositivo > 1.05) return 1.0f;
            Dimension tela = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
            double escalaResolucao = Math.max(tela.width / 1600.0, tela.height / 900.0);
            return (float) Math.max(1.0, Math.min(1.4, escalaResolucao));
        } catch (HeadlessException erro) {
            return 1.0f;
        }
    }

    private void configurarEventos() {
        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { atualizarModelo(busca.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { atualizarModelo(busca.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { atualizarModelo(busca.getText()); }
        });
        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) atualizarFaixaSelecionada();
        });
        lista.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && lista.getSelectedValue() != null) iniciarReproducao();
            }
        });
        capa.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { atualizarImagemCapa(); }
        });
    }

    private void atualizarModelo(String texto) {
        if (modelo == null) return;
        File selecionado = lista == null ? null : lista.getSelectedValue();
        String termo = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        modelo.clear();
        for (File musica : biblioteca) {
            if (termo.isEmpty() || musica.getName().toLowerCase(Locale.ROOT).contains(termo)) {
                modelo.addElement(musica);
            }
        }
        if (selecionado != null && modelo.contains(selecionado)) lista.setSelectedValue(selecionado, true);
        if (contador != null) {
            boolean filtrando = busca != null && !busca.getText().isBlank();
            String total = biblioteca.size() + (biblioteca.size() == 1 ? " faixa" : " faixas");
            contador.setText(filtrando
                    ? modelo.size() + " de " + total : total);
        }
    }

    private void atualizarFaixaSelecionada() {
        File selecionada = lista.getSelectedValue();
        if (selecionada == null) return;
        tituloFaixa.setText(selecionada.getName());
        status.setText("FAIXA SELECIONADA");
        botaoCapa.setEnabled(true);
        mostrarCapa(selecionada);
        int indice = biblioteca.indexOf(selecionada);
        if (indice >= 0) filaAudio.setIndiceAtual(indice);
        if (arquivoSelecionadoNoTocador != null && !selecionada.equals(arquivoSelecionadoNoTocador)) {
            fecharAudio();
        }
        atualizarBotaoReproducao();
    }

    private void adicionarMusicas() {
        JFileChooser seletor = new JFileChooser(pastaMusicas);
        seletor.setDialogTitle("Adicionar músicas ao PlayIt");
        seletor.setMultiSelectionEnabled(true);
        seletor.setFileSelectionMode(JFileChooser.FILES_ONLY);
        seletor.setAcceptAllFileFilterUsed(false);
        seletor.setFileFilter(new FileNameExtensionFilter("Músicas MP3 e WAV", "mp3", "wav"));
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File[] escolhidas = seletor.getSelectedFiles();
        if (escolhidas == null || escolhidas.length == 0) escolhidas = new File[]{seletor.getSelectedFile()};
        int adicionadas = 0;
        try {
            for (File origem : escolhidas) {
                if (!ehFormatoAceito(origem)) continue;
                File destino = copiarParaBiblioteca(origem);
                if (!biblioteca.contains(destino)) {
                    biblioteca.add(destino);
                    adicionadas++;
                }
            }
            ordenarBiblioteca();
            sincronizarFilaAudio();
            atualizarModelo(busca.getText());
            status.setText(adicionadas + (adicionadas == 1 ? " FAIXA ADICIONADA" : " FAIXAS ADICIONADAS"));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível copiar a música:\n" + ex.getMessage(),
                    "Erro ao adicionar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private File copiarParaBiblioteca(File origem) throws IOException {
        File destino = new File(pastaMusicas, origem.getName());
        if (destino.exists()) {
            if (destino.getCanonicalFile().equals(origem.getCanonicalFile())) return destino;
            if (destino.length() == origem.length()) return destino;
            String nome = origem.getName();
            int ponto = nome.lastIndexOf('.');
            String base = ponto > 0 ? nome.substring(0, ponto) : nome;
            String ext = ponto > 0 ? nome.substring(ponto) : "";
            int n = 2;
            do { destino = new File(pastaMusicas, base + " (" + n++ + ")" + ext); }
            while (destino.exists());
        }
        Files.copy(origem.toPath(), destino.toPath(), StandardCopyOption.COPY_ATTRIBUTES);
        return destino;
    }

    private void alternarReproducao() {
        File selecionada = lista.getSelectedValue();
        if (selecionada == null) {
            status.setText("SELECIONE UMA FAIXA PRIMEIRO");
            return;
        }
        int indice = biblioteca.indexOf(selecionada);
        if (indice >= 0) filaAudio.setIndiceAtual(indice);
        if (tocador.isTocando()) {
            tocador.pause();
            reproduzindo = false;
            status.setText("REPRODUÇÃO PAUSADA");
        } else if (tocador.isCarregado() && selecionada.equals(arquivoSelecionadoNoTocador)) {
            tocador.play();
            reproduzindo = tocador.isTocando();
            status.setText(reproduzindo ? "REPRODUZINDO" : "PRONTO PARA REPRODUZIR");
        } else {
            iniciarReproducao();
        }
        atualizarBotaoReproducao();
    }

    private void iniciarReproducao() {
        File arquivo = lista.getSelectedValue();
        if (arquivo == null) return;
        int indice = biblioteca.indexOf(arquivo);
        if (indice < 0) return;
        filaAudio.setIndiceAtual(indice);
        if (arquivoSelecionadoNoTocador != null && !arquivoSelecionadoNoTocador.equals(arquivo)) {
            tocador.fechar();
        }
        arquivoSelecionadoNoTocador = arquivo;
        tocador.play();
        reproduzindo = tocador.isTocando();
        if (reproduzindo) {
            tituloFaixa.setText(arquivo.getName());
            status.setText("REPRODUZINDO");
        }
        atualizarBotaoReproducao();
    }

    private void fecharAudio() {
        tocador.fechar();
        arquivoSelecionadoNoTocador = null;
        reproduzindo = false;
        atualizarBotaoReproducao();
    }

    private void atualizarBotaoReproducao() {
        if (botaoPlay != null) botaoPlay.setText(reproduzindo ? "Pausar" : "Reproduzir");
    }

    private void mudarFaixa(int direcao) {
        if (modelo.isEmpty()) return;
        boolean estavaTocando = tocador.isTocando() || reproduzindo;
        int atual = lista.getSelectedIndex();
        int proximo = atual < 0 ? (direcao > 0 ? 0 : modelo.size() - 1)
                : (atual + direcao + modelo.size()) % modelo.size();
        fecharAudio();
        lista.setSelectedIndex(proximo);
        lista.ensureIndexIsVisible(proximo);
        if (estavaTocando) iniciarReproducao();
    }

    private void escolherCapa() {
        File selecionada = lista.getSelectedValue();
        if (selecionada == null) {
            status.setText("SELECIONE UMA FAIXA PRIMEIRO");
            return;
        }
        JFileChooser seletor = new JFileChooser(pastaCapas);
        seletor.setDialogTitle("Escolher capa de " + selecionada.getName());
        seletor.setAcceptAllFileFilterUsed(false);
        seletor.setFileFilter(new FileNameExtensionFilter("Imagens PNG e JPG", "png", "jpg", "jpeg"));
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            File origem = seletor.getSelectedFile();
            String nomeDestino = nomeSeguro(selecionada.getName()) + ".png";
            File destino = new File(pastaCapas, nomeDestino);
            BufferedImage imagem = javax.imageio.ImageIO.read(origem);
            if (imagem == null) throw new IOException("O arquivo selecionado não é uma imagem válida.");
            javax.imageio.ImageIO.write(imagem, "png", destino);
            capas.setProperty(selecionada.getName(), nomeDestino);
            try (java.io.Writer escritor = Files.newBufferedWriter(arquivoCapas.toPath(), java.nio.charset.StandardCharsets.UTF_8)) {
                capas.store(escritor, "Capas do PlayIt");
            }
            mostrarCapa(selecionada);
            status.setText("CAPA ATUALIZADA");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível salvar a capa:\n" + ex.getMessage(),
                    "Erro ao salvar capa", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String nomeSeguro(String nome) {
        return nome.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private void carregarPreferenciasDeCapas() {
        if (!arquivoCapas.isFile()) return;
        try (java.io.Reader leitor = Files.newBufferedReader(arquivoCapas.toPath(), java.nio.charset.StandardCharsets.UTF_8)) {
            capas.load(leitor);
        } catch (IOException ex) {
            System.err.println("Não foi possível carregar capas salvas: " + ex.getMessage());
        }
    }

    private void mostrarCapa(File musica) {
        String nome = capas.getProperty(musica.getName());
        File arquivo = nome == null ? null : new File(pastaCapas, nome);
        ImageIcon imagem = arquivo != null && arquivo.isFile() ? new ImageIcon(arquivo.getAbsolutePath()) : capaPadrao;
        capaAtual = imagem;
        atualizarImagemCapa();
    }

    private ImageIcon criarCapaPadrao() {
        int tamanho = 600;
        BufferedImage imagem = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagem.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(33, 38, 50), tamanho, tamanho, new Color(64, 76, 100)));
        g.fillRect(0, 0, tamanho, tamanho);
        g.setColor(new Color(10, 12, 16));
        g.fillOval(90, 55, 420, 420);
        g.setColor(new Color(255, 255, 255, 25));
        for (int r = 120; r < 410; r += 22) g.drawOval(300 - r, 265 - r, 2 * r, 2 * r);
        g.setColor(new Color(236, 238, 243));
        g.fillOval(230, 195, 140, 140);
        g.setColor(VERMELHO);
        g.fillOval(285, 250, 30, 30);
        g.setColor(Color.WHITE);
        g.setFont(fonte(Font.BOLD, 66));
        centralizarTexto(g, "PLAYIT", 300, 535);
        g.dispose();
        return new ImageIcon(imagem);
    }

    private void centralizarTexto(Graphics2D g, String texto, int centro, int y) {
        g.drawString(texto, centro - g.getFontMetrics().stringWidth(texto) / 2, y);
    }

    private void atualizarImagemCapa() {
        if (capa == null || capaAtual == null) return;
        int disponivel = Math.min(capa.getWidth(), capa.getHeight()) - 12;
        if (disponivel < 30) return;
        Image original = capaAtual.getImage();
        int w = original.getWidth(null), h = original.getHeight(null);
        if (w <= 0 || h <= 0) return;
        double escala = Math.min((double) disponivel / w, (double) disponivel / h);
        int nw = Math.max(1, (int) (w * escala));
        int nh = Math.max(1, (int) (h * escala));
        BufferedImage saida = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = saida.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(original, 0, 0, nw, nh, null);
        g.dispose();
        capa.setText("");
        capa.setIcon(new ImageIcon(saida));
    }

    private void alternarTema() {
        temaEscuro = !temaEscuro;
        botaoTema.setText(temaEscuro ? "Tema claro" : "Tema escuro");
        aplicarTema();
    }

    private void aplicarTema() {
        Color fundo = temaEscuro ? FUNDO_ESCURO : FUNDO_CLARO;
        Color cartao = temaEscuro ? CARTAO_ESCURO : CARTAO_CLARO;
        Color listaCor = temaEscuro ? LISTA_ESCURO : LISTA_CLARO;
        Color texto = temaEscuro ? TEXTO_ESCURO : TEXTO_CLARO;
        Color secundario = temaEscuro ? TEXTO_SECUNDARIO_ESCURO : TEXTO_SECUNDARIO_CLARO;
        Color borda = temaEscuro ? BORDA_ESCURO : BORDA_CLARO;
        getContentPane().setBackground(fundo);
        pintarComponentes(getContentPane(), cartao, listaCor, texto, secundario, borda);
        if (botaoPlay != null) {
            botaoPlay.setBackground(VERMELHO);
            botaoPlay.setForeground(Color.WHITE);
        }
        botaoTema.setForeground(texto);
        botaoTema.setBackground(temaEscuro ? new Color(43, 49, 61) : new Color(231, 234, 240));
        revalidate();
        repaint();
    }

    private void pintarComponentes(java.awt.Container container, Color cartao, Color listaCor,
            Color texto, Color secundario, Color borda) {
        for (java.awt.Component c : container.getComponents()) {
            if (c instanceof JPanel p) {
                boolean ehCartao = p == cartaoCapa || p == cartaoBiblioteca || p == cartaoRodape;
                if (ehCartao) p.setBorder(BorderFactory.createLineBorder(borda, 1, true));
                p.setBackground(ehCartao ? cartao : fundoAtual());
                p.setOpaque(ehCartao);
            }
            if (c instanceof JLabel l) {
                Object property = l.getClientProperty("secundario");
                l.setForeground(Boolean.TRUE.equals(property) ? secundario : texto);
            } else if (c instanceof JTextField t) {
                t.setBackground(listaCor);
                t.setForeground(texto);
                t.setCaretColor(texto);
                t.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(borda, 1, true),
                        BorderFactory.createEmptyBorder(9, 12, 9, 12)));
            } else if (c instanceof JList<?> l) {
                l.setBackground(listaCor);
                l.setForeground(texto);
            } else if (c instanceof JButton b) {
                b.setForeground(texto);
                if (b != botaoPlay) b.setBackground(temaEscuro ? new Color(43, 49, 61) : new Color(231, 234, 240));
            } else if (c instanceof JScrollPane sp) {
                sp.setBorder(BorderFactory.createEmptyBorder());
                sp.getViewport().setBackground(listaCor);
            } else if (c instanceof JSplitPane sp) {
                sp.setBackground(fundoAtual());
                sp.setBorder(BorderFactory.createEmptyBorder());
            }
            if (c instanceof java.awt.Container filho) pintarComponentes(filho, cartao, listaCor, texto, secundario, borda);
        }
    }

    private Color fundoAtual() { return temaEscuro ? FUNDO_ESCURO : FUNDO_CLARO; }

    private void configurarIcone() {
        java.net.URL url = getClass().getResource("/imagens/27846aeb-2f74-421b-81c0-29d4d62114c2.jpg");
        if (url == null) url = getClass().getResource("/imagens/PlayIt.png");
        if (url != null) setIconImage(new ImageIcon(url).getImage());
    }

    private final class RenderizadorMusicas extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override public java.awt.Component getListCellRendererComponent(JList<?> lista, Object valor,
                int indice, boolean selecionado, boolean foco) {
            JLabel label = (JLabel) super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
            if (valor instanceof File arquivo) label.setText("♫   " + arquivo.getName());
            label.setFont(fonte(Font.PLAIN, 14));
            label.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            label.setOpaque(true);
            label.setBackground(selecionado
                    ? (temaEscuro ? new Color(91, 43, 59) : new Color(249, 220, 228))
                    : (temaEscuro ? LISTA_ESCURO : LISTA_CLARO));
            label.setForeground(temaEscuro ? TEXTO_ESCURO : TEXTO_CLARO);
            return label;
        }
    }

    /** Toda forma de abrir a janela usa a mesma rotina e começa maximizada. */
    public static void abrirJanela() {
        Runnable tarefa = () -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            JanelaPlayIt janela = new JanelaPlayIt();
            janela.setVisible(true);
            janela.setExtendedState(JFrame.MAXIMIZED_BOTH);
            SwingUtilities.invokeLater(() -> janela.divisoria.setDividerLocation(0.40));
        };
        if (SwingUtilities.isEventDispatchThread()) tarefa.run();
        else SwingUtilities.invokeLater(tarefa);
    }

    public static void main(String[] args) { abrirJanela(); }
}
