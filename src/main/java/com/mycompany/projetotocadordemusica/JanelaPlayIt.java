package com.mycompany.projetotocadordemusica;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;

// Janela principal do ProjetoTocadorDeMusica - Interface gráfica do player
public class JanelaPlayIt extends JFrame {

    private static final long serialVersionUID = 1L;

    private String usuarioLogado = "Convidado";
    private ImageIcon iconePerfilUsuario;
    private GerenciadorPastas gerenciadorPastas;

    private JLabel musicaAtual;
    private JLabel capaMusica;
    private JLabel contadorMusicas;
    private JLabel mensagemListaVazia;
    private JLabel instrucaoListaVazia;
    private JLabel statusAtual;
    private JLabel labelTempoAtual;
    private JLabel labelTempoTotal;
    private JLabel logoCabecalho;

    private BotaoPlayIt botaoPlayPause;
    private BotaoPlayIt botaoAnterior;
    private BotaoPlayIt botaoProxima;
    private BotaoPlayIt botaoEscolherPasta;
    private BotaoPlayIt botaoEscolherCapa;
    private BotaoPlayIt botaoCapaAleatoria;
    private BotaoPlayIt botaoLimparBusca;
    private BotaoPlayIt botaoTema;
    private BotaoPlayIt botaoConta;
    private BotaoPlayIt botaoAdicionarVazio;
    private JCheckBox checkReproducaoAuto;
    private BarraProgressoPlayIt barraDuracao;

    private DefaultListModel<File> modeloMusicas;
    private JList<File> listaMusicas;
    private JTextField campoBusca;

    private JPanel painelConteudoLista;
    private CardLayout layoutConteudoLista;
    private JSplitPane divisoriaPrincipal;
    private PainelCartao painelCapa;
    private PainelCartao painelLista;
    private PainelCartao painelControles;

    private final ArrayList<File> todasAsMusicas = new ArrayList<>();
    private final Map<String, ImageIcon> capasEmMemoria = new HashMap<>();

    private ImageIcon imagemCapaAtual;
    private boolean tocando = false;
    private boolean temaEscuro = true;
    private Timer timerAtualizacao;

    private int segundosSimulados = 0;
    private final int duracaoSimulada = 185;

    // Paleta de cores para o tema escuro
    private static final Color FUNDO_ESCURO = new Color(11, 13, 18);
    private static final Color CARTAO_ESCURO = new Color(20, 23, 31);
    private static final Color SUPERFICIE_ESCURO = new Color(28, 32, 42);
    private static final Color BOTAO_ESCURO = new Color(40, 46, 58);
    private static final Color BOTAO_HOVER_ESCURO = new Color(56, 64, 80);
    private static final Color BOTAO_PRESSIONADO_ESCURO = new Color(32, 37, 47);
    private static final Color TEXTO_ESCURO = new Color(246, 247, 250);
    private static final Color TEXTO_SECUNDARIO_ESCURO = new Color(160, 169, 184);
    private static final Color SELECAO_ESCURO = new Color(68, 40, 96);
    private static final Color BORDA_ESCURO = new Color(46, 52, 66);

    // Paleta de cores para o tema claro
    private static final Color FUNDO_CLARO = new Color(241, 243, 247);
    private static final Color CARTAO_CLARO = new Color(255, 255, 255);
    private static final Color SUPERFICIE_CLARO = new Color(246, 248, 252);
    private static final Color BOTAO_CLARO = new Color(230, 234, 242);
    private static final Color BOTAO_HOVER_CLARO = new Color(214, 220, 232);
    private static final Color BOTAO_PRESSIONADO_CLARO = new Color(198, 205, 218);
    private static final Color TEXTO_CLARO = new Color(26, 30, 40);
    private static final Color TEXTO_SECUNDARIO_CLARO = new Color(96, 105, 120);
    private static final Color SELECAO_CLARO = new Color(234, 218, 250);
    private static final Color BORDA_CLARO = new Color(218, 223, 234);

    // Cores de destaque e acentuação
    private static final Color DESTAQUE = new Color(124, 58, 237);
    private static final Color DESTAQUE_HOVER = new Color(139, 92, 246);
    private static final Color DESTAQUE_PRESSIONADO = new Color(109, 40, 217);
    private static final Color DESTAQUE_BRILHO = new Color(167, 139, 250);
    private static final Color TEXTO_DESTAQUE = Color.WHITE;

    private Color corFundoAtual, corCartaoAtual, corSuperficieAtual, corBotaoAtual;
    private Color corBotaoHoverAtual, corBotaoPressionadoAtual, corTextoAtual;
    private Color corTextoSecundarioAtual, corSelecaoAtual, corBordaAtual;

    private static final int BOTAO_SECUNDARIO = 0;
    private static final int BOTAO_PRINCIPAL = 1;
    private static final int BOTAO_DISCRETO = 2;

    public JanelaPlayIt() {
        this("Usuário PlayIt");
    }

    public JanelaPlayIt(String usuarioLogado) {
        if (usuarioLogado != null && !usuarioLogado.isBlank()) {
            this.usuarioLogado = usuarioLogado;
        }

        // Inicializa o gerenciador de pastas para recursos locais
        try {
            gerenciadorPastas = new GerenciadorPastas();
        } catch (IOException e) {
            gerenciadorPastas = null;
        }

        setTitle("PlayIt - Studio Player");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 720));
        setSize(1320, 840);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        configurarIconeJanela();
        criarComponentes();
        organizarJanela();
        configurarEventos();
        aplicarTema();
        iniciarTemporizadorProgresso();

        carregarPastaPadraoInicial();

        SwingUtilities.invokeLater(() -> {
            divisoriaPrincipal.setDividerLocation(0.45);
            ajustarCapaAoPainel();
        });
    }

    // Instancia e configura os componentes visuais principais
    private void criarComponentes() {
        musicaAtual = new JLabel("Nenhuma faixa selecionada");
        statusAtual = new JLabel("PRONTO PARA TOCAR");
        capaMusica = new JLabel("", SwingConstants.CENTER);
        contadorMusicas = new JLabel("0 faixas");
        labelTempoAtual = new JLabel("00:00");
        labelTempoTotal = new JLabel("00:00");

        logoCabecalho = new JLabel(carregarLogoPlayIt(42));

        capaMusica.setPreferredSize(new Dimension(440, 440));
        capaMusica.setMinimumSize(new Dimension(140, 140));

        botaoPlayPause = new BotaoPlayIt("Reproduzir", BOTAO_PRINCIPAL);
        botaoPlayPause.setIcon(new IconePlayIt(TipoIcone.PLAY, 20));

        botaoAnterior = new BotaoPlayIt("Anterior", BOTAO_SECUNDARIO);
        botaoAnterior.setIcon(new IconePlayIt(TipoIcone.ANTERIOR, 18));

        botaoProxima = new BotaoPlayIt("Próxima", BOTAO_SECUNDARIO);
        botaoProxima.setIcon(new IconePlayIt(TipoIcone.PROXIMA, 18));

        botaoEscolherPasta = new BotaoPlayIt("Abrir pasta", BOTAO_SECUNDARIO);
        botaoEscolherPasta.setIcon(new IconePlayIt(TipoIcone.PASTA, 18));

        botaoEscolherCapa = new BotaoPlayIt("Capa do PC", BOTAO_SECUNDARIO);
        botaoEscolherCapa.setIcon(new IconePlayIt(TipoIcone.CAPA, 17));

        botaoCapaAleatoria = new BotaoPlayIt("Capa Aleatória", BOTAO_DISCRETO);
        botaoCapaAleatoria.setIcon(new IconePlayIt(TipoIcone.ESTRELAS, 17));

        botaoLimparBusca = new BotaoPlayIt("Limpar", BOTAO_DISCRETO);
        botaoLimparBusca.setIcon(new IconePlayIt(TipoIcone.LIMPAR, 15));

        botaoTema = new BotaoPlayIt("Tema claro", BOTAO_DISCRETO);
        botaoTema.setIcon(new IconePlayIt(TipoIcone.SOL, 17));

        botaoConta = new BotaoPlayIt(usuarioLogado, BOTAO_SECUNDARIO);
        botaoConta.setIcon(new IconePlayIt(TipoIcone.USUARIO, 17));

        checkReproducaoAuto = new JCheckBox("Auto-play");
        checkReproducaoAuto.setFont(new Font("Segoe UI", Font.BOLD, 12));
        checkReproducaoAuto.setOpaque(false);
        checkReproducaoAuto.setFocusPainted(false);
        checkReproducaoAuto.setSelected(true);
        checkReproducaoAuto.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        barraDuracao = new BarraProgressoPlayIt();

        campoBusca = new JTextField();
        modeloMusicas = new DefaultListModel<>();
        listaMusicas = new JList<>(modeloMusicas);
        listaMusicas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaMusicas.setFixedCellHeight(56);

        imagemCapaAtual = obterCapaSegura();
        capaMusica.setIcon(imagemCapaAtual);

        atualizarRendererLista();
        atualizarBotaoPlayPause();
    }

    // Obtém uma capa de forma segura para evitar exceções
    private ImageIcon obterCapaSegura() {
        if (gerenciadorPastas != null) {
            try {
                return gerenciadorPastas.mudarCapa();
            } catch (IOException ignored) {}
        }
        return new ImageIcon(new BufferedImage(400, 400, BufferedImage.TYPE_INT_RGB));
    }

    // Carrega o logotipo padrão do projeto
    private ImageIcon carregarLogoPlayIt(int tamanho) {
        if (gerenciadorPastas != null) {
            try {
                ImageIcon iconeReal = gerenciadorPastas.getIconePlayIt();
                if (iconeReal != null) {
                    Image img = iconeReal.getImage().getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH);
                    return new ImageIcon(img);
                }
            } catch (IOException ignored) {}
        }
        return new ImageIcon(desenharLogoPlayItVetorial(tamanho));
    }

    // Renderiza um logotipo vetorial alternativo caso o arquivo não seja encontrado
    private BufferedImage desenharLogoPlayItVetorial(int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(14, 14, 18));
        g2.fill(new RoundRectangle2D.Double(0, 0, tamanho, tamanho, tamanho * 0.25, tamanho * 0.25));

        double pad = tamanho * 0.24;
        Path2D triangulo = new Path2D.Double();
        triangulo.moveTo(pad + 2, pad);
        triangulo.lineTo(tamanho - pad, tamanho / 2.0);
        triangulo.lineTo(pad + 2, tamanho - pad);
        triangulo.closePath();

        g2.setPaint(new GradientPaint(0, 0, new Color(217, 70, 239), tamanho, tamanho, new Color(14, 165, 233)));
        g2.setStroke(new BasicStroke(Math.max(3f, tamanho * 0.11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(triangulo);
        g2.dispose();
        return img;
    }

    // Configura o ícone exibido na barra de título da janela
    private void configurarIconeJanela() {
        if (gerenciadorPastas != null) {
            try {
                ImageIcon logo = gerenciadorPastas.getIconePlayIt();
                if (logo != null && logo.getImage() != null) {
                    Image imagem = logo.getImage();
                    setIconImage(imagem);
                    setIconImages(Arrays.asList(
                            imagem.getScaledInstance(16, 16, Image.SCALE_SMOOTH),
                            imagem.getScaledInstance(32, 32, Image.SCALE_SMOOTH),
                            imagem.getScaledInstance(48, 48, Image.SCALE_SMOOTH)));
                    return;
                }
            } catch (IOException ignored) {}
        }
        ImageIcon logoFallback = carregarLogoPlayIt(64);
        if (logoFallback != null && logoFallback.getImage() != null) {
            setIconImage(logoFallback.getImage());
        }
    }

    // Define a organização estrutural de layouts da janela
    private void organizarJanela() {
        getContentPane().setLayout(new BorderLayout(18, 16));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarAreaPrincipal(), BorderLayout.CENTER);
        add(criarBarraControles(), BorderLayout.SOUTH);

        atualizarEstadoLista();
    }

    // Constrói o painel de cabeçalho superior
    private JPanel criarCabecalho() {
        JPanel cabecalho = painelTransparente(new BorderLayout(20, 0));

        JPanel esquerda = painelTransparente(new FlowLayout(FlowLayout.LEFT, 12, 0));
        esquerda.add(logoCabecalho);

        JPanel textosLogo = painelTransparente(new GridLayout(0, 1, 0, 2));
        JLabel tituloAplicacao = new JLabel("PLAYIT");
        tituloAplicacao.setFont(new Font("Segoe UI", Font.BOLD, 25));
        JLabel subtituloAplicacao = new JLabel("STUDIO AUDIO PLAYER");
        subtituloAplicacao.setFont(new Font("Segoe UI", Font.BOLD, 10));
        marcarComoSecundario(subtituloAplicacao);
        textosLogo.add(tituloAplicacao);
        textosLogo.add(subtituloAplicacao);
        esquerda.add(textosLogo);

        JPanel centro = painelTransparente(new GridLayout(0, 1, 0, 3));
        statusAtual.setHorizontalAlignment(SwingConstants.CENTER);
        statusAtual.setFont(new Font("Segoe UI", Font.BOLD, 10));
        marcarComoSecundario(statusAtual);

        musicaAtual.setHorizontalAlignment(SwingConstants.CENTER);
        musicaAtual.setFont(new Font("Segoe UI", Font.BOLD, 18));
        centro.add(statusAtual);
        centro.add(musicaAtual);

        JPanel ladoDireito = painelTransparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        contadorMusicas.setFont(new Font("Segoe UI", Font.BOLD, 12));
        marcarComoSecundario(contadorMusicas);

        botaoTema.setPreferredSize(new Dimension(138, 42));
        botaoConta.setPreferredSize(new Dimension(185, 42));

        ladoDireito.add(contadorMusicas);
        ladoDireito.add(botaoTema);
        ladoDireito.add(botaoConta);

        cabecalho.add(esquerda, BorderLayout.WEST);
        cabecalho.add(centro, BorderLayout.CENTER);
        cabecalho.add(ladoDireito, BorderLayout.EAST);
        return cabecalho;
    }

    // Configura a área central dividida entre capa e biblioteca
    private JSplitPane criarAreaPrincipal() {
        painelCapa = new PainelCartao(new BorderLayout(0, 14));
        painelCapa.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel tituloCapa = new JLabel("TOCANDO AGORA", SwingConstants.CENTER);
        tituloCapa.setFont(new Font("Segoe UI", Font.BOLD, 11));
        marcarComoSecundario(tituloCapa);

        capaMusica.setHorizontalAlignment(SwingConstants.CENTER);
        capaMusica.setVerticalAlignment(SwingConstants.CENTER);
        capaMusica.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { ajustarCapaAoPainel(); }
        });

        JPanel rodapeCapa = painelTransparente(new GridLayout(1, 2, 10, 0));
        botaoEscolherCapa.setPreferredSize(new Dimension(150, 42));
        botaoCapaAleatoria.setPreferredSize(new Dimension(150, 42));
        rodapeCapa.add(botaoEscolherCapa);
        rodapeCapa.add(botaoCapaAleatoria);

        painelCapa.add(tituloCapa, BorderLayout.NORTH);
        painelCapa.add(capaMusica, BorderLayout.CENTER);
        painelCapa.add(rodapeCapa, BorderLayout.SOUTH);

        painelLista = new PainelCartao(new BorderLayout(0, 14));
        painelLista.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        painelLista.add(criarTopoBiblioteca(), BorderLayout.NORTH);
        painelLista.add(criarConteudoBiblioteca(), BorderLayout.CENTER);

        divisoriaPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, painelCapa, painelLista);
        divisoriaPrincipal.setResizeWeight(0.45);
        divisoriaPrincipal.setContinuousLayout(true);
        divisoriaPrincipal.setBorder(BorderFactory.createEmptyBorder());
        divisoriaPrincipal.setOpaque(false);
        return divisoriaPrincipal;
    }

    // Cria o painel superior da biblioteca com campo de busca
    private JPanel criarTopoBiblioteca() {
        JPanel topo = painelTransparente(new BorderLayout(0, 12));
        JPanel linhaTitulo = painelTransparente(new BorderLayout());
        JLabel tituloBiblioteca = new JLabel("SUA BIBLIOTECA");
        tituloBiblioteca.setFont(new Font("Segoe UI", Font.BOLD, 15));
        linhaTitulo.add(tituloBiblioteca, BorderLayout.WEST);

        JLabel dica = new JLabel("Selecione a pasta onde estão suas músicas");
        dica.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        marcarComoSecundario(dica);
        linhaTitulo.add(dica, BorderLayout.EAST);

        JPanel linhaBusca = painelTransparente(new BorderLayout(10, 0));
        campoBusca.setPreferredSize(new Dimension(180, 42));
        botaoLimparBusca.setPreferredSize(new Dimension(105, 42));
        linhaBusca.add(campoBusca, BorderLayout.CENTER);
        linhaBusca.add(botaoLimparBusca, BorderLayout.EAST);

        topo.add(linhaTitulo, BorderLayout.NORTH);
        topo.add(linhaBusca, BorderLayout.CENTER);
        return topo;
    }

    // Constrói o conteúdo dinâmico da listagem de faixas
    private JPanel criarConteudoBiblioteca() {
        layoutConteudoLista = new CardLayout();
        painelConteudoLista = painelTransparente(layoutConteudoLista);

        JScrollPane rolagem = new JScrollPane(listaMusicas);
        rolagem.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.getVerticalScrollBar().setUnitIncrement(18);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        painelConteudoLista.add(rolagem, "lista");

        JPanel painelVazio = painelTransparente(new GridBagLayout());
        JPanel boxVazio = painelTransparente(new GridLayout(0, 1, 0, 12));

        JLabel iconeVazio = new JLabel(new IconePlayIt(TipoIcone.MUSICA, 52));
        iconeVazio.setHorizontalAlignment(SwingConstants.CENTER);
        iconeVazio.setForeground(DESTAQUE);

        mensagemListaVazia = new JLabel("Nenhuma pasta de músicas carregada", SwingConstants.CENTER);
        mensagemListaVazia.setFont(new Font("Segoe UI", Font.BOLD, 16));

        instrucaoListaVazia = new JLabel("Escolha a pasta do seu PC com arquivos MP3 ou WAV.", SwingConstants.CENTER);
        instrucaoListaVazia.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        marcarComoSecundario(instrucaoListaVazia);

        botaoAdicionarVazio = new BotaoPlayIt("Selecionar pasta de músicas", BOTAO_PRINCIPAL);
        botaoAdicionarVazio.setIcon(new IconePlayIt(TipoIcone.PASTA, 18));
        botaoAdicionarVazio.setPreferredSize(new Dimension(260, 46));
        botaoAdicionarVazio.addActionListener(e -> selecionarPastaMusicas());

        boxVazio.add(iconeVazio);
        boxVazio.add(mensagemListaVazia);
        boxVazio.add(instrucaoListaVazia);
        boxVazio.add(botaoAdicionarVazio);
        painelVazio.add(boxVazio);

        painelConteudoLista.add(painelVazio, "vazio");
        return painelConteudoLista;
    }

    // Monta a barra inferior de controles de reprodução
    private JPanel criarBarraControles() {
        painelControles = new PainelCartao(new BorderLayout(0, 10));
        painelControles.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel painelProgresso = painelTransparente(new BorderLayout(14, 0));
        labelTempoAtual.setFont(new Font("Segoe UI", Font.BOLD, 12));
        marcarComoSecundario(labelTempoAtual);
        labelTempoTotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        marcarComoSecundario(labelTempoTotal);

        painelProgresso.add(labelTempoAtual, BorderLayout.WEST);
        painelProgresso.add(barraDuracao, BorderLayout.CENTER);
        painelProgresso.add(labelTempoTotal, BorderLayout.EAST);

        JPanel linhaBotoes = painelTransparente(new BorderLayout());
        JPanel esquerda = painelTransparente(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botaoEscolherPasta.setPreferredSize(new Dimension(150, 44));
        esquerda.add(botaoEscolherPasta);

        JPanel centro = painelTransparente(new FlowLayout(FlowLayout.CENTER, 12, 0));
        botaoAnterior.setPreferredSize(new Dimension(135, 44));
        botaoPlayPause.setPreferredSize(new Dimension(175, 50));
        botaoProxima.setPreferredSize(new Dimension(135, 44));
        centro.add(botaoAnterior);
        centro.add(botaoPlayPause);
        centro.add(botaoProxima);

        JPanel direita = painelTransparente(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        direita.add(checkReproducaoAuto);

        linhaBotoes.add(esquerda, BorderLayout.WEST);
        linhaBotoes.add(centro, BorderLayout.CENTER);
        linhaBotoes.add(direita, BorderLayout.EAST);

        painelControles.add(painelProgresso, BorderLayout.NORTH);
        painelControles.add(linhaBotoes, BorderLayout.CENTER);
        return painelControles;
    }

    // Registra os listeners de eventos de interface e controle
    private void configurarEventos() {
        botaoPlayPause.addActionListener(e -> {
            if (listaMusicas.isSelectionEmpty()) {
                statusAtual.setText("SELECIONE UMA FAIXA PRIMEIRO");
                return;
            }
            tocando = !tocando;
            atualizarBotaoPlayPause();
            statusAtual.setText(tocando ? "TOCANDO AGORA" : "PAUSADO");
        });

        botaoProxima.addActionListener(e -> selecionarMusica(1));
        botaoAnterior.addActionListener(e -> selecionarMusica(-1));

        botaoEscolherPasta.addActionListener(e -> selecionarPastaMusicas());
        botaoEscolherCapa.addActionListener(e -> escolherCapaDoComputador());
        
        botaoCapaAleatoria.addActionListener(e -> {
            imagemCapaAtual = obterCapaSegura();
            File sel = listaMusicas.getSelectedValue();
            if (sel != null) {
                capasEmMemoria.put(sel.getName(), imagemCapaAtual);
            }
            ajustarCapaAoPainel();
            statusAtual.setText("NOVA CAPA ALEATÓRIA SORTEADA");
        });

        botaoTema.addActionListener(e -> alternarTema());
        botaoLimparBusca.addActionListener(e -> campoBusca.setText(""));
        botaoConta.addActionListener(e -> abrirMenuContas());

        barraDuracao.setAoMudarPosicao(novaPosicao -> {
            segundosSimulados = novaPosicao;
            atualizarRelogioVisual(segundosSimulados, barraDuracao.getMaximo());
        });

        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrarMusicas(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrarMusicas(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrarMusicas(); }
        });

        listaMusicas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                File selecionada = listaMusicas.getSelectedValue();
                if (selecionada != null) {
                    musicaAtual.setText(selecionada.getName());
                    statusAtual.setText("FAIXA CARREGADA");
                    segundosSimulados = 0;
                    barraDuracao.setValores(0, duracaoSimulada);
                    atualizarRelogioVisual(0, duracaoSimulada);
                    mostrarCapaDaMusica(selecionada);
                    botaoEscolherCapa.setEnabled(true);
                } else {
                    botaoEscolherCapa.setEnabled(false);
                }
            }
        });

        listaMusicas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && listaMusicas.getSelectedValue() != null) {
                    tocando = true;
                    atualizarBotaoPlayPause();
                    statusAtual.setText("TOCANDO AGORA");
                }
            }
        });

        botaoEscolherCapa.setEnabled(false);
    }

    // Inicializa o temporizador responsável por atualizar o progresso de reprodução
    private void iniciarTemporizadorProgresso() {
        timerAtualizacao = new Timer(500, e -> {
            if (tocando && !barraDuracao.estaArrastando()) {
                if (segundosSimulados < duracaoSimulada) {
                    segundosSimulados++;
                    barraDuracao.setValores(segundosSimulados, duracaoSimulada);
                    atualizarRelogioVisual(segundosSimulados, duracaoSimulada);
                } else if (checkReproducaoAuto.isSelected()) {
                    selecionarMusica(1);
                } else {
                    tocando = false;
                    atualizarBotaoPlayPause();
                    statusAtual.setText("REPRODUÇÃO CONCLUÍDA");
                }
            }
        });
        timerAtualizacao.start();
    }

    private void atualizarRelogioVisual(int atuais, int totais) {
        labelTempoAtual.setText(formatarSegundos(atuais));
        labelTempoTotal.setText(formatarSegundos(totais));
    }

    private String formatarSegundos(int totalSegundos) {
        int min = Math.max(0, totalSegundos) / 60;
        int seg = Math.max(0, totalSegundos) % 60;
        return String.format("%02d:%02d", min, seg);
    }

    // Exibe o menu suspenso de gerenciamento de perfil do usuário
    private void abrirMenuContas() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(corCartaoAtual);
        menu.setBorder(BorderFactory.createLineBorder(corBordaAtual, 1));

        JMenuItem infoPerfil = new JMenuItem("Perfil: " + usuarioLogado);
        infoPerfil.setEnabled(false);
        infoPerfil.setFont(new Font("Segoe UI", Font.BOLD, 12));
        infoPerfil.setForeground(corTextoAtual);

        JMenuItem itemMudarNome = new JMenuItem("Alterar nome da conta");
        itemMudarNome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        itemMudarNome.setBackground(corCartaoAtual);
        itemMudarNome.setForeground(corTextoAtual);
        itemMudarNome.addActionListener(e -> {
            String novoNome = JOptionPane.showInputDialog(this, "Digite seu novo nome de usuário:", usuarioLogado);
            if (novoNome != null && !novoNome.isBlank()) {
                usuarioLogado = novoNome.trim();
                botaoConta.setText(usuarioLogado);
                statusAtual.setText("NOME DE USUÁRIO ATUALIZADO");
            }
        });

        JMenuItem itemMudarFoto = new JMenuItem("Alterar foto de perfil");
        itemMudarFoto.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        itemMudarFoto.setBackground(corCartaoAtual);
        itemMudarFoto.setForeground(corTextoAtual);
        itemMudarFoto.addActionListener(e -> {
            JFileChooser seletor = new JFileChooser();
            seletor.setDialogTitle("Escolher foto de perfil");
            seletor.setFileFilter(new FileNameExtensionFilter("Imagens (PNG, JPG)", "png", "jpg", "jpeg"));
            if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    BufferedImage img = ImageIO.read(seletor.getSelectedFile());
                    if (img != null) {
                        Image redimensionada = img.getScaledInstance(24, 24, Image.SCALE_SMOOTH);
                        iconePerfilUsuario = new ImageIcon(redimensionada);
                        botaoConta.setIcon(iconePerfilUsuario);
                        statusAtual.setText("FOTO DE PERFIL ATUALIZADA");
                    }
                } catch (IOException ignored) {}
            }
        });

        JMenuItem itemTrocarConta = new JMenuItem("Sair / Entrar com outro perfil");
        itemTrocarConta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        itemTrocarConta.setBackground(corCartaoAtual);
        itemTrocarConta.setForeground(corTextoAtual);
        itemTrocarConta.addActionListener(e -> {
            if (timerAtualizacao != null) timerAtualizacao.stop();
            dispose();
            SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
        });

        menu.add(infoPerfil);
        menu.addSeparator();
        menu.add(itemMudarNome);
        menu.add(itemMudarFoto);
        menu.addSeparator();
        menu.add(itemTrocarConta);
        menu.show(botaoConta, 0, botaoConta.getHeight() + 4);
    }

    private void carregarPastaPadraoInicial() {
        if (gerenciadorPastas != null) {
            File pastaPadrao = gerenciadorPastas.getPastaMusicas().toFile();
            if (pastaPadrao.exists() && pastaPadrao.isDirectory()) {
                todasAsMusicas.clear();
                escanearMusicasNaPasta(pastaPadrao);
                ordenarMusicas();
                filtrarMusicas();
            }
        }
    }

    // Abre o seletor para carregar arquivos de áudio do sistema
    private void selecionarPastaMusicas() {
        File pastaInicial = (gerenciadorPastas != null) ? gerenciadorPastas.getPastaPrincipal().toFile() : new File(System.getProperty("user.home"));
        JFileChooser seletor = new JFileChooser(pastaInicial);
        seletor.setDialogTitle("Selecione a pasta com suas músicas");
        seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File pastaEscolhida = seletor.getSelectedFile();
        if (pastaEscolhida == null || !pastaEscolhida.isDirectory()) return;

        todasAsMusicas.clear();
        escanearMusicasNaPasta(pastaEscolhida);
        ordenarMusicas();
        filtrarMusicas();

        statusAtual.setText("PASTA CARREGADA: " + pastaEscolhida.getName().toUpperCase(Locale.ROOT));
    }

    // Varre recursivamente a pasta selecionada em busca de arquivos de áudio suportados
    private void escanearMusicasNaPasta(File pasta) {
        File[] itens = pasta.listFiles();
        if (itens == null) return;
        for (File item : itens) {
            if (item.isDirectory()) {
                escanearMusicasNaPasta(item);
            } else if (ehArquivoDeMusica(item)) {
                todasAsMusicas.add(item);
            }
        }
    }

    private boolean ehArquivoDeMusica(File arquivo) {
        String nome = arquivo.getName().toLowerCase(Locale.ROOT);
        return arquivo.isFile() && (nome.endsWith(".mp3") || nome.endsWith(".wav"));
    }

    private void ordenarMusicas() {
        todasAsMusicas.sort(Comparator.comparing(f -> f.getName().toLowerCase(Locale.ROOT)));
    }

    // Filtra a exibição das músicas com base no termo digitado na busca
    private void filtrarMusicas() {
        String termo = campoBusca.getText().trim().toLowerCase(Locale.ROOT);
        File selecionada = listaMusicas.getSelectedValue();

        modeloMusicas.clear();
        for (File musica : todasAsMusicas) {
            if (termo.isEmpty() || musica.getName().toLowerCase(Locale.ROOT).contains(termo)) {
                modeloMusicas.addElement(musica);
            }
        }
        if (selecionada != null && modeloMusicas.contains(selecionada)) {
            listaMusicas.setSelectedValue(selecionada, true);
        }
        atualizarEstadoLista();
    }

    private void atualizarEstadoLista() {
        if (modeloMusicas == null || layoutConteudoLista == null) return;
        int total = todasAsMusicas.size();
        int visiveis = modeloMusicas.getSize();
        boolean buscando = campoBusca != null && !campoBusca.getText().trim().isEmpty();
        contadorMusicas.setText(buscando ? visiveis + " de " + total + " faixas" : total + " faixas");

        if (visiveis > 0) {
            layoutConteudoLista.show(painelConteudoLista, "lista");
            return;
        }

        if (total == 0) {
            mensagemListaVazia.setText("Nenhuma pasta de músicas carregada");
            instrucaoListaVazia.setText("Escolha a pasta do seu PC com arquivos MP3 ou WAV.");
            botaoAdicionarVazio.setVisible(true);
        } else {
            mensagemListaVazia.setText("Nenhuma faixa encontrada na busca");
            instrucaoListaVazia.setText("Tente digitar outro nome.");
            botaoAdicionarVazio.setVisible(false);
        }
        layoutConteudoLista.show(painelConteudoLista, "vazio");
    }

    private void selecionarMusica(int passo) {
        int quantidade = modeloMusicas.getSize();
        if (quantidade == 0) return;
        int indice = listaMusicas.getSelectedIndex();
        indice = (indice < 0) ? (passo > 0 ? 0 : quantidade - 1) : (indice + passo + quantidade) % quantidade;
        listaMusicas.setSelectedIndex(indice);
        listaMusicas.ensureIndexIsVisible(indice);
    }

    private void mostrarCapaDaMusica(File musica) {
        ImageIcon capaSalva = capasEmMemoria.get(musica.getName());
        imagemCapaAtual = (capaSalva != null) ? capaSalva : obterCapaSegura();
        ajustarCapaAoPainel();
    }

    // Ajusta o redimensionamento da imagem de capa proporcionalmente ao painel
    private void ajustarCapaAoPainel() {
        if (capaMusica == null || imagemCapaAtual == null) return;
        int disponivel = Math.min(capaMusica.getWidth(), capaMusica.getHeight()) - 8;
        if (disponivel < 60) return;

        Image original = imagemCapaAtual.getImage();
        int w = original.getWidth(null), h = original.getHeight(null);
        if (w <= 0 || h <= 0) return;

        double escala = Math.min((double) disponivel / w, (double) disponivel / h);
        int nw = Math.max(1, (int) Math.round(w * escala));
        int nh = Math.max(1, (int) Math.round(h * escala));

        capaMusica.setIcon(new ImageIcon(arredondarImagem(original, nw, nh)));
    }

    private BufferedImage arredondarImagem(Image origem, int largura, int altura) {
        BufferedImage saida = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = saida.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setClip(new RoundRectangle2D.Float(0, 0, largura, altura, 24, 24));
        g2.drawImage(origem, 0, 0, largura, altura, null);
        g2.dispose();
        return saida;
    }

    private void escolherCapaDoComputador() {
        File musica = listaMusicas.getSelectedValue();
        if (musica == null) return;

        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Escolher capa para " + musica.getName());
        seletor.setFileFilter(new FileNameExtensionFilter("Imagens (PNG, JPG)", "png", "jpg", "jpeg"));
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            BufferedImage img = ImageIO.read(seletor.getSelectedFile());
            if (img != null) {
                capasEmMemoria.put(musica.getName(), new ImageIcon(img));
                mostrarCapaDaMusica(musica);
                statusAtual.setText("CAPA APLICADA À FAIXA");
            }
        } catch (IOException ignored) {}
    }

    // Alterna o esquema de cores entre o tema claro e o tema escuro
    private void alternarTema() {
        temaEscuro = !temaEscuro;
        botaoTema.setText(temaEscuro ? "Tema claro" : "Tema escuro");
        botaoTema.setIcon(new IconePlayIt(temaEscuro ? TipoIcone.SOL : TipoIcone.LUA, 17));
        aplicarTema();
    }

    // Aplica dinamicamente as cores de tema por toda a árvore de componentes
    private void aplicarTema() {
        corFundoAtual = temaEscuro ? FUNDO_ESCURO : FUNDO_CLARO;
        corCartaoAtual = temaEscuro ? CARTAO_ESCURO : CARTAO_CLARO;
        corSuperficieAtual = temaEscuro ? SUPERFICIE_ESCURO : SUPERFICIE_CLARO;
        corBotaoAtual = temaEscuro ? BOTAO_ESCURO : BOTAO_CLARO;
        corBotaoHoverAtual = temaEscuro ? BOTAO_HOVER_ESCURO : BOTAO_HOVER_CLARO;
        corBotaoPressionadoAtual = temaEscuro ? BOTAO_PRESSIONADO_ESCURO : BOTAO_PRESSIONADO_CLARO;
        corTextoAtual = temaEscuro ? TEXTO_ESCURO : TEXTO_CLARO;
        corTextoSecundarioAtual = temaEscuro ? TEXTO_SECUNDARIO_ESCURO : TEXTO_SECUNDARIO_CLARO;
        corSelecaoAtual = temaEscuro ? SELECAO_ESCURO : SELECAO_CLARO;
        corBordaAtual = temaEscuro ? BORDA_ESCURO : BORDA_CLARO;

        aplicarCoresRecursivamente(this);
        getContentPane().setBackground(corFundoAtual);
        if (getContentPane() instanceof JComponent c) c.setOpaque(true);
        checkReproducaoAuto.setForeground(corTextoSecundarioAtual);
        barraDuracao.atualizarCores(corBotaoAtual, DESTAQUE, DESTAQUE_BRILHO);

        atualizarRendererLista();
        atualizarBotaoPlayPause();
        revalidate();
        repaint();
    }

    private void aplicarCoresRecursivamente(Component comp) {
        if (comp instanceof BotaoPlayIt b) {
            b.atualizarPaleta(corBotaoAtual, corBotaoHoverAtual, corBotaoPressionadoAtual,
                    corTextoAtual, DESTAQUE, DESTAQUE_HOVER, DESTAQUE_PRESSIONADO, TEXTO_DESTAQUE);
        } else if (comp instanceof JTextField campo) {
            campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            campo.setBackground(corSuperficieAtual);
            campo.setForeground(corTextoAtual);
            campo.setCaretColor(corTextoAtual);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(corBordaAtual, 1, true),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        } else if (comp instanceof JList<?> lista) {
            lista.setBackground(corSuperficieAtual);
            lista.setForeground(corTextoAtual);
        } else if (comp instanceof JLabel rotulo) {
            boolean sec = Boolean.TRUE.equals(((JComponent) rotulo).getClientProperty("playit-secundario"));
            rotulo.setForeground(sec ? corTextoSecundarioAtual : corTextoAtual);
        } else if (comp instanceof PainelCartao cartao) {
            cartao.setCores(corCartaoAtual, corBordaAtual);
        } else if (comp instanceof JScrollPane rolagem) {
            rolagem.setOpaque(false);
            rolagem.getViewport().setBackground(corSuperficieAtual);
        } else if (comp instanceof JSplitPane div) {
            div.setBackground(corFundoAtual);
            div.setDividerSize(12);
        }

        if (comp instanceof Container container) {
            for (Component filho : container.getComponents()) {
                aplicarCoresRecursivamente(filho);
            }
        }
    }

    private void atualizarRendererLista() {
        if (listaMusicas == null) return;
        listaMusicas.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean selecionado, boolean foco) {
                JLabel rotulo = (JLabel) super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
                if (valor instanceof File arquivo) {
                    rotulo.setText(arquivo.getName());
                    rotulo.setIcon(new IconePlayIt(TipoIcone.MUSICA, 18));
                    rotulo.setIconTextGap(13);
                }
                rotulo.setFont(new Font("Segoe UI", selecionado ? Font.BOLD : Font.PLAIN, 14));
                rotulo.setOpaque(true);
                rotulo.setBackground(selecionado ? corSelecaoAtual : corSuperficieAtual);
                rotulo.setForeground(corTextoAtual);
                rotulo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, selecionado ? DESTAQUE : corBordaAtual),
                        BorderFactory.createEmptyBorder(8, 14, 8, 14)));
                return rotulo;
            }
        });
    }

    private void atualizarBotaoPlayPause() {
        if (botaoPlayPause == null) return;
        botaoPlayPause.setText(tocando ? "Pausar" : "Reproduzir");
        botaoPlayPause.setIcon(new IconePlayIt(tocando ? TipoIcone.PAUSAR : TipoIcone.PLAY, 20));
    }

    private JPanel painelTransparente(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private void marcarComoSecundario(JLabel rotulo) {
        rotulo.putClientProperty("playit-secundario", Boolean.TRUE);
        rotulo.setForeground(corTextoSecundarioAtual == null ? TEXTO_SECUNDARIO_ESCURO : corTextoSecundarioAtual);
    }

    // Componente customizado para a barra de progresso do áudio
    static class BarraProgressoPlayIt extends JComponent {
        private static final long serialVersionUID = 1L;
        private int atual = 0;
        private int maximo = 100;
        private boolean hover = false;
        private boolean arrastando = false;
        private Color corTrilha = BOTAO_ESCURO;
        private Color corProgresso = DESTAQUE;
        private Color corBolinha = DESTAQUE_BRILHO;
        private IntConsumer aoMudarPosicao;

        BarraProgressoPlayIt() {
            setPreferredSize(new Dimension(200, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            MouseAdapter mouse = new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { arrastando = true; atualizarPorMouse(e.getX()); }
                @Override public void mouseDragged(MouseEvent e) { if (arrastando) atualizarPorMouse(e.getX()); }
                @Override public void mouseReleased(MouseEvent e) {
                    if (arrastando) {
                        atualizarPorMouse(e.getX());
                        arrastando = false;
                        if (aoMudarPosicao != null) aoMudarPosicao.accept(atual);
                        repaint();
                    }
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        private void atualizarPorMouse(int mouseX) {
            int margem = 8;
            int larguraUtil = Math.max(1, getWidth() - margem * 2);
            double proporcao = Math.max(0.0, Math.min(1.0, (double) (mouseX - margem) / larguraUtil));
            atual = (int) Math.round(proporcao * maximo);
            repaint();
        }

        void setValores(int atual, int maximo) {
            this.maximo = Math.max(1, maximo);
            this.atual = Math.max(0, Math.min(this.maximo, atual));
            repaint();
        }

        int getMaximo() { return maximo; }
        boolean estaArrastando() { return arrastando; }
        void setAoMudarPosicao(IntConsumer listener) { this.aoMudarPosicao = listener; }

        void atualizarCores(Color trilha, Color progresso, Color bolinha) {
            this.corTrilha = trilha;
            this.corProgresso = progresso;
            this.corBolinha = bolinha;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int margem = 8;
            int larguraUtil = getWidth() - margem * 2;
            int alturaTrilha = (hover || arrastando) ? 8 : 6;
            int yTrilha = (getHeight() - alturaTrilha) / 2;

            g2.setColor(corTrilha);
            g2.fill(new RoundRectangle2D.Float(margem, yTrilha, larguraUtil, alturaTrilha, alturaTrilha, alturaTrilha));

            double proporcao = (double) atual / Math.max(1, maximo);
            int larguraPreenchida = (int) Math.round(larguraUtil * proporcao);
            g2.setColor(corProgresso);
            g2.fill(new RoundRectangle2D.Float(margem, yTrilha, larguraPreenchida, alturaTrilha, alturaTrilha, alturaTrilha));

            if (hover || arrastando) {
                int raioBolinha = 14;
                int xBolinha = margem + larguraPreenchida - (raioBolinha / 2);
                int yBolinha = (getHeight() - raioBolinha) / 2;
                g2.setColor(corBolinha);
                g2.fill(new Ellipse2D.Float(xBolinha, yBolinha, raioBolinha, raioBolinha));
            }
            g2.dispose();
        }
    }

    // Painel decorativo com bordas arredondadas simulando cartões
    static class PainelCartao extends JPanel {
        private static final long serialVersionUID = 1L;
        private Color corFundo = CARTAO_ESCURO;
        private Color corBorda = BORDA_ESCURO;

        PainelCartao(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        void setCores(Color fundo, Color borda) {
            this.corFundo = fundo;
            this.corBorda = borda;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(corFundo);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24));
            g2.setColor(corBorda);
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Botão estilizado com suporte a efeitos visuais customizados
    static class BotaoPlayIt extends JButton {
        private static final long serialVersionUID = 1L;
        private final int tipo;
        private Color corFundo = BOTAO_ESCURO, corHover = BOTAO_HOVER_ESCURO, corPressionada = BOTAO_PRESSIONADO_ESCURO;
        private Color corTexto = TEXTO_ESCURO, corDestaque = DESTAQUE, corDestaqueHover = DESTAQUE_HOVER;
        private Color corDestaquePressionado = DESTAQUE_PRESSIONADO, corTextoDestaque = TEXTO_DESTAQUE;

        BotaoPlayIt(String texto, int tipo) {
            super(texto);
            this.tipo = tipo;
            setUI(new BasicButtonUI() {
                @Override
                protected void paintText(Graphics g, AbstractButton botao, Rectangle areaTexto, String texto) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(botao.getFont());
                    FontMetrics m = g2.getFontMetrics();
                    Color c = botao.getForeground();
                    if (!botao.isEnabled()) c = new Color(c.getRed(), c.getGreen(), c.getBlue(), 110);
                    g2.setColor(c);
                    g2.drawString(texto, areaTexto.x, areaTexto.y + m.getAscent());
                    g2.dispose();
                }
            });
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(tipo == BOTAO_PRINCIPAL ? TEXTO_DESTAQUE : TEXTO_ESCURO);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setIconTextGap(9);
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void atualizarPaleta(Color f, Color h, Color p, Color t, Color d, Color dh, Color dp, Color td) {
            this.corFundo = f; this.corHover = h; this.corPressionada = p; this.corTexto = t;
            this.corDestaque = d; this.corDestaqueHover = dh; this.corDestaquePressionado = dp; this.corTextoDestaque = td;
            setForeground(tipo == BOTAO_PRINCIPAL ? td : t);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ButtonModel m = getModel();
            boolean ativo = isEnabled();
            boolean press = ativo && m.isPressed() && m.isArmed();
            boolean sobre = ativo && m.isRollover();

            Color base = (tipo == BOTAO_PRINCIPAL)
                    ? (press ? corDestaquePressionado : (sobre ? corDestaqueHover : corDestaque))
                    : (tipo == BOTAO_DISCRETO)
                    ? (press ? corPressionada : (sobre ? corHover : null))
                    : (press ? corPressionada : (sobre ? corHover : corFundo));

            if (!ativo) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            RoundRectangle2D forma = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            if (base != null) {
                g2.setColor(base);
                g2.fill(forma);
            }
            if (tipo == BOTAO_DISCRETO) {
                g2.setColor(new Color(corTexto.getRed(), corTexto.getGreen(), corTexto.getBlue(), 45));
                g2.draw(forma);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    enum TipoIcone {
        PLAY, PAUSAR, ANTERIOR, PROXIMA, PASTA, CAPA, ESTRELAS, LIMPAR, SOL, LUA, MUSICA, USUARIO
    }

    // Renderizador de ícones vetoriais internos
    static class IconePlayIt implements Icon {
        private final TipoIcone tipo;
        private final int tamanho;

        IconePlayIt(TipoIcone tipo, int tamanho) {
            this.tipo = tipo;
            this.tamanho = tamanho;
        }

        @Override public int getIconWidth() { return tamanho; }
        @Override public int getIconHeight() { return tamanho; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color cor = (c != null && c.getForeground() != null) ? c.getForeground() : Color.WHITE;
            if (c != null && !c.isEnabled()) cor = new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 110);
            g2.setColor(cor);
            g2.translate(x, y);
            g2.scale(tamanho / 24.0, tamanho / 24.0);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (tipo) {
                case PLAY -> desenharTriangulo(g2, 7.5, 4.8, 19.5, 12, 7.5, 19.2);
                case PAUSAR -> {
                    g2.fill(new RoundRectangle2D.Double(6, 4.5, 4.4, 15, 2, 2));
                    g2.fill(new RoundRectangle2D.Double(13.6, 4.5, 4.4, 15, 2, 2));
                }
                case ANTERIOR -> {
                    g2.fill(new RoundRectangle2D.Double(4.5, 5, 2.6, 14, 1.2, 1.2));
                    desenharTriangulo(g2, 19.5, 5.2, 8.5, 12, 19.5, 18.8);
                }
                case PROXIMA -> {
                    g2.fill(new RoundRectangle2D.Double(16.9, 5, 2.6, 14, 1.2, 1.2));
                    desenharTriangulo(g2, 4.5, 5.2, 15.5, 12, 4.5, 18.8);
                }
                case PASTA -> {
                    g2.draw(new RoundRectangle2D.Double(3, 6, 18, 13, 3, 3));
                    g2.drawLine(3, 9, 21, 9);
                }
                case CAPA -> {
                    g2.draw(new RoundRectangle2D.Double(3.5, 4.5, 17, 15, 4, 4));
                    g2.fill(new Ellipse2D.Double(7.2, 8.2, 3.2, 3.2));
                }
                case ESTRELAS -> {
                    g2.draw(new Ellipse2D.Double(5, 5, 14, 14));
                    g2.fill(new Ellipse2D.Double(10, 10, 4, 4));
                }
                case LIMPAR -> {
                    g2.draw(new Line2D.Double(6.5, 6.5, 17.5, 17.5));
                    g2.draw(new Line2D.Double(17.5, 6.5, 6.5, 17.5));
                }
                case SOL -> {
                    g2.fill(new Ellipse2D.Double(7.8, 7.8, 8.4, 8.4));
                    for (int i = 0; i < 8; i++) {
                        double a = Math.PI / 4 * i;
                        g2.draw(new Line2D.Double(12 + Math.cos(a) * 7.4, 12 + Math.sin(a) * 7.4,
                                12 + Math.cos(a) * 10, 12 + Math.sin(a) * 10));
                    }
                }
                case LUA -> {
                    Area lua = new Area(new Ellipse2D.Double(4, 4, 16, 16));
                    lua.subtract(new Area(new Ellipse2D.Double(9, 1.5, 15, 15)));
                    g2.fill(lua);
                }
                case USUARIO -> {
                    g2.fill(new Ellipse2D.Double(8.5, 4.5, 7, 7));
                    g2.draw(new Arc2D.Double(5, 13, 14, 9, 0, 180, Arc2D.OPEN));
                }
                case MUSICA -> {
                    g2.fill(new Ellipse2D.Double(5, 14, 6, 5));
                    g2.fill(new Ellipse2D.Double(14, 12, 6, 5));
                    g2.drawLine(11, 16, 11, 5);
                    g2.drawLine(20, 14, 20, 3);
                    g2.drawLine(11, 5, 20, 3);
                }
            }
            g2.dispose();
        }

        private void desenharTriangulo(Graphics2D g2, double x1, double y1, double x2, double y2, double x3, double y3) {
            Path2D.Double t = new Path2D.Double();
            t.moveTo(x1, y1);
            t.lineTo(x2, y2);
            t.lineTo(x3, y3);
            t.closePath();
            g2.fill(t);
        }
    }
}