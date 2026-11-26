package com.mycompany.projetotocadordemusica;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Properties;

/*
 * Janela principal do PlayIt.
 * Esta classe monta a interface e recebe as ações do usuário.
 * As operações de música, capas e aparência ficam organizadas em métodos separados.
 */
public class JanelaPlayIt extends JFrame {

    // Componentes que mostram a faixa atual e permitem controlar a reprodução.
    private JLabel musicaAtual;
    private JLabel capaMusica;
    private JButton botaoPlayPause;
    private JButton botaoAnterior;
    private JButton botaoProxima;
    private JButton botaoAdicionar;

    private DefaultListModel<File> modeloMusicas;
    private JList<File> listaMusicas;

    // O estado visual do botão acompanha esta variável.
    private boolean tocando = false;
    private boolean temaEscuro = true;
    private JButton botaoTema;

    // A paleta fica centralizada para manter os dois temas consistentes.
    private static final Color FUNDO_ESCURO = new Color(15, 15, 18);
    private static final Color PAINEL_ESCURO = new Color(25, 25, 31);
    private static final Color SUPERFICIE_ESCURO = new Color(34, 34, 42);
    private static final Color BOTAO_ESCURO = new Color(48, 48, 58);
    private static final Color BOTAO_HOVER_ESCURO = new Color(65, 65, 77);
    private static final Color TEXTO_ESCURO = new Color(245, 245, 248);
    private static final Color TEXTO_SECUNDARIO_ESCURO = new Color(169, 169, 180);
    private static final Color SELECAO_ESCURO = new Color(91, 48, 65);
    private static final Color BORDA_ESCURO = new Color(55, 55, 65);

    private static final Color FUNDO_CLARO = new Color(242, 243, 247);
    private static final Color PAINEL_CLARO = new Color(255, 255, 255);
    private static final Color SUPERFICIE_CLARO = new Color(248, 249, 252);
    private static final Color BOTAO_CLARO = new Color(231, 233, 239);
    private static final Color BOTAO_HOVER_CLARO = new Color(215, 218, 227);
    private static final Color TEXTO_CLARO = new Color(31, 32, 39);
    private static final Color TEXTO_SECUNDARIO_CLARO = new Color(105, 108, 119);
    private static final Color SELECAO_CLARO = new Color(246, 218, 225);
    private static final Color BORDA_CLARO = new Color(220, 222, 230);

    // O vermelho é a cor de destaque nos dois temas, principalmente no botão de reprodução.
    private static final Color DESTAQUE = new Color(177, 35, 61);
    private static final Color DESTAQUE_HOVER = new Color(145, 25, 49);
    private static final Color TEXTO_DESTAQUE = Color.WHITE;

    private Color corFundoAtual = FUNDO_ESCURO;
    private Color corPainelAtual = PAINEL_ESCURO;
    private Color corSuperficieAtual = SUPERFICIE_ESCURO;
    private Color corBotaoAtual = BOTAO_ESCURO;
    private Color corBotaoHoverAtual = BOTAO_HOVER_ESCURO;
    private Color corTextoAtual = TEXTO_ESCURO;
    private Color corTextoSecundarioAtual = TEXTO_SECUNDARIO_ESCURO;
    private Color corSelecaoAtual = SELECAO_ESCURO;
    private Color corBordaAtual = BORDA_ESCURO;

    /*
     * Primeiro configuramos a janela e criamos os componentes.
     * Depois organizamos cada painel, conectamos os eventos e aplicamos o tema inicial.
     * Mantive essa ordem para que nenhum método tente usar um componente ainda não criado.
     */
    public JanelaPlayIt() {
        setTitle("PlayIt");
        setSize(1240, 760);
        setMinimumSize(new Dimension(980, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        configurarIconeJanela();

        criarComponentes();
        organizarJanela();
        configurarEventos();
        aplicarTema();
    }

    // Estes campos guardam os componentes e os dados usados em várias partes da janela.
    // Caminhos das pastas e arquivos usados para guardar músicas, capas e ícones.
    private File pastaMusicas;
    private File pastaCapas;
    private File pastaIcones;
    private File arquivoPreferenciasCapas;
    private javax.swing.JTextField campoBusca;
    private JButton botaoEscolherCapa;
    private JButton botaoLimparBusca;
    private JLabel contadorMusicas;
    private JLabel mensagemListaVazia;
    private JPanel painelConteudoLista;
    private CardLayout layoutConteudoLista;
    private java.util.ArrayList<File> todasAsMusicas = new java.util.ArrayList<>();
    private java.util.Properties capasPorMusica = new java.util.Properties();
    private ImageIcon capaPadrao;
    private ImageIcon iconePlay;
    private ImageIcon iconePause;
    private ImageIcon imagemCapaAtual;
    private JPanel painelCapa;
    private JPanel painelSuperior;
    private JPanel painelBotoes;
    private JLabel tituloAplicacao;
    private JLabel subtituloAplicacao;
    private JLabel tituloBiblioteca;

    // Cria os componentes visuais e prepara as pastas usadas pelo programa.
    private void criarComponentes() {
        musicaAtual = new JLabel("Nenhuma música selecionada");
        capaMusica = new JLabel("Capa da música", SwingConstants.CENTER);

        botaoPlayPause = new JButton("Play");
        botaoAnterior = new JButton("Anterior");
        botaoProxima = new JButton("Próxima");
        botaoAdicionar = new JButton("Adicionar música");
        botaoEscolherCapa = new JButton("Escolher capa");
        botaoLimparBusca = new JButton("Limpar busca");
        botaoTema = new JButton("Modo claro");
        campoBusca = new javax.swing.JTextField();
        contadorMusicas = new JLabel("0 músicas");

        // A biblioteca de músicas fica separada das pastas de capas e ícones.
        // No Windows, o caminho será algo como C:\Users\SeuUsuario\MusicasPlayIt.
        pastaMusicas = new File(System.getProperty("user.home"), "MusicasPlayIt");
        File pastaOneDrive = obterPastaOneDrive();
        pastaCapas = new File(pastaOneDrive, "CapaMusicaPlayIt");
        pastaIcones = new File(pastaOneDrive, "PlayPausePlayIt");
        arquivoPreferenciasCapas = new File(pastaCapas, "capas.properties");
        pastaMusicas.mkdirs();
        pastaCapas.mkdirs();
        copiarCapaPadraoParaPasta();

        modeloMusicas = new DefaultListModel<>();
        listaMusicas = new JList<>(modeloMusicas);
        listaMusicas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        capaPadrao = carregarCapaPadrao();
        imagemCapaAtual = capaPadrao;
        capaMusica.setIcon(capaPadrao);
        capaMusica.setText("");

        carregarCapasSalvas();
        carregarMusicasDaPasta();
        carregarIconesPlayPause();
        atualizarBotaoPlayPause();
    }

    // O caminho abaixo corresponde a src/main/resources/imagens no projeto Maven.
    // A extensão é procurada automaticamente para aceitar PNG, JPG, JPEG ou GIF.
    private void configurarIconeJanela() {
        String nomeBase = "/imagens/27846aeb-2f74-421b-81c0-29d4d62114c2";
        String[] extensoes = {"", ".png", ".jpg", ".jpeg", ".gif", ".bmp"};
        java.net.URL recurso = null;

        for (String extensao : extensoes) {
            recurso = getClass().getResource(nomeBase + extensao);
            if (recurso != null) {
                break;
            }
        }

        // Mantém um caminho antigo como alternativa, caso o logotipo tenha outro nome no projeto.
        if (recurso == null) {
            recurso = getClass().getResource("/PlayIt.png");
        }

        if (recurso != null) {
            Image imagem = new ImageIcon(recurso).getImage();
            setIconImage(imagem);
            setIconImages(java.util.Arrays.asList(
                    imagem.getScaledInstance(16, 16, Image.SCALE_SMOOTH),
                    imagem.getScaledInstance(32, 32, Image.SCALE_SMOOTH),
                    imagem.getScaledInstance(48, 48, Image.SCALE_SMOOTH),
                    imagem.getScaledInstance(64, 64, Image.SCALE_SMOOTH)));
        } else {
            System.err.println("Ícone não encontrado. Confira src/main/resources/imagens/27846aeb-2f74-421b-81c0-29d4d62114c2 com a extensão correta.");
        }
    }

    // Este método troca o estado do tema e pede para a janela atualizar as cores.
    private void alternarTema() {
        temaEscuro = !temaEscuro;
        botaoTema.setText(temaEscuro ? "Modo claro" : "Modo escuro");
        aplicarTema();
    }

    /*
     * Atualiza a paleta inteira. A interface usa apenas Swing, então não há
     * dependência extra para instalar nem alteração necessária no pom.xml.
     */
    private void aplicarTema() {
        corFundoAtual = temaEscuro ? FUNDO_ESCURO : FUNDO_CLARO;
        corPainelAtual = temaEscuro ? PAINEL_ESCURO : PAINEL_CLARO;
        corSuperficieAtual = temaEscuro ? SUPERFICIE_ESCURO : SUPERFICIE_CLARO;
        corBotaoAtual = temaEscuro ? BOTAO_ESCURO : BOTAO_CLARO;
        corBotaoHoverAtual = temaEscuro ? BOTAO_HOVER_ESCURO : BOTAO_HOVER_CLARO;
        corTextoAtual = temaEscuro ? TEXTO_ESCURO : TEXTO_CLARO;
        corTextoSecundarioAtual = temaEscuro
                ? TEXTO_SECUNDARIO_ESCURO : TEXTO_SECUNDARIO_CLARO;
        corSelecaoAtual = temaEscuro ? SELECAO_ESCURO : SELECAO_CLARO;
        corBordaAtual = temaEscuro ? BORDA_ESCURO : BORDA_CLARO;

        UIManager.put("Panel.background", corPainelAtual);
        UIManager.put("Label.foreground", corTextoAtual);
        UIManager.put("Button.background", corBotaoAtual);
        UIManager.put("Button.foreground", corTextoAtual);
        UIManager.put("Button.focus", corBordaAtual);
        UIManager.put("TextField.background", corSuperficieAtual);
        UIManager.put("TextField.foreground", corTextoAtual);
        UIManager.put("TextField.caretForeground", corTextoAtual);
        UIManager.put("List.background", corSuperficieAtual);
        UIManager.put("List.foreground", corTextoAtual);
        UIManager.put("List.selectionBackground", corSelecaoAtual);
        UIManager.put("List.selectionForeground", corTextoAtual);
        UIManager.put("ScrollPane.background", corPainelAtual);
        UIManager.put("Viewport.background", corSuperficieAtual);
        UIManager.put("OptionPane.background", corPainelAtual);
        UIManager.put("OptionPane.messageForeground", corTextoAtual);
        UIManager.put("SplitPane.background", corFundoAtual);

        // Atualiza a aparência padrão e depois reaplica as cores diretamente nos componentes.
        SwingUtilities.updateComponentTreeUI(this);
        getContentPane().setBackground(corFundoAtual);
        aplicarCoresRecursivamente(this);
        atualizarRendererLista();
        revalidate();
        repaint();
    }

    // Aplicamos as cores diretamente para que o botão nunca fique com texto branco em fundo branco.
    private void aplicarCoresRecursivamente(Component componente) {
        if (componente instanceof JButton botao) {
            estilizarBotao(botao);
        } else if (componente instanceof JTextField campo) {
            campo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            campo.setBackground(corSuperficieAtual);
            campo.setForeground(corTextoAtual);
            campo.setCaretColor(corTextoAtual);
            campo.setSelectionColor(corSelecaoAtual);
            campo.setSelectedTextColor(corTextoAtual);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(corBordaAtual, 1, true),
                    BorderFactory.createEmptyBorder(9, 12, 9, 12)));
            campo.setOpaque(true);
        } else if (componente instanceof JList<?> lista) {
            lista.setBackground(corSuperficieAtual);
            lista.setForeground(corTextoAtual);
            lista.setSelectionBackground(corSelecaoAtual);
            lista.setSelectionForeground(corTextoAtual);
            lista.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            lista.setFixedCellHeight(48);
        } else if (componente instanceof JLabel rotulo) {
            rotulo.setForeground(corTextoAtual);
        } else if (componente instanceof JScrollPane rolagem) {
            rolagem.setBackground(corSuperficieAtual);
            rolagem.getViewport().setBackground(corSuperficieAtual);
            rolagem.setBorder(BorderFactory.createLineBorder(corBordaAtual, 1, true));
        } else if (componente instanceof JViewport viewport) {
            viewport.setBackground(corSuperficieAtual);
        } else if (componente instanceof JSplitPane divisoria) {
            divisoria.setBackground(corPainelAtual);
            divisoria.setBorder(BorderFactory.createEmptyBorder());
            divisoria.setDividerSize(10);
        } else if (componente instanceof JPanel painelComponente) {
            painelComponente.setBackground(corPainelAtual);
            painelComponente.setOpaque(true);
        }

        if (componente instanceof Container container) {
            for (Component filho : container.getComponents()) {
                aplicarCoresRecursivamente(filho);
            }
        }
    }

    // Cada botão recebe fundo, texto, borda e tamanho adequados ao tema atual.
    private void estilizarBotao(JButton botao) {
        boolean principal = botao == botaoPlayPause;
        Color fundo = principal ? DESTAQUE : corBotaoAtual;
        Color texto = principal ? TEXTO_DESTAQUE : corTextoAtual;
        Color borda = principal ? DESTAQUE : corBordaAtual;

        botao.setFont(new Font("Segoe UI", Font.BOLD, principal ? 15 : 13));
        botao.setBackground(fundo);
        botao.setForeground(texto);
        botao.setOpaque(true);
        botao.setContentAreaFilled(true);
        botao.setBorderPainted(true);
        botao.setFocusPainted(false);
        botao.setRolloverEnabled(true);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borda, 1, true),
                BorderFactory.createEmptyBorder(10, 17, 10, 17)));

        if (botao == botaoPlayPause) {
            botao.setPreferredSize(new Dimension(154, 54));
        } else if (botao == botaoAnterior || botao == botaoProxima) {
            botao.setPreferredSize(new Dimension(132, 48));
        } else if (botao == botaoAdicionar) {
            botao.setPreferredSize(new Dimension(178, 48));
        } else if (botao == botaoTema) {
            botao.setPreferredSize(new Dimension(148, 44));
        } else if (botao == botaoEscolherCapa) {
            botao.setPreferredSize(new Dimension(160, 44));
        } else if (botao == botaoLimparBusca) {
            botao.setPreferredSize(new Dimension(112, 42));
        }

        // O efeito de passar o mouse acompanha a paleta do tema sem alterar a ação do botão.
        if (!Boolean.TRUE.equals(botao.getClientProperty("playit-hover-configurado"))) {
            botao.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    botao.setBackground(botao == botaoPlayPause
                            ? DESTAQUE_HOVER : corBotaoHoverAtual);
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    botao.setBackground(botao == botaoPlayPause
                            ? DESTAQUE : corBotaoAtual);
                }
            });
            botao.putClientProperty("playit-hover-configurado", Boolean.TRUE);
        }
    }

    // O renderizador também é atualizado para que a lista acompanhe a troca de tema.
    private void atualizarRendererLista() {
        if (listaMusicas == null) {
            return;
        }

        listaMusicas.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean selecionado, boolean foco) {
                JLabel rotulo = (JLabel) super.getListCellRendererComponent(
                        lista, valor, indice, selecionado, foco);
                if (valor instanceof File arquivo) {
                    rotulo.setText("  " + arquivo.getName());
                }
                rotulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                rotulo.setOpaque(true);
                rotulo.setBackground(selecionado ? corSelecaoAtual : corSuperficieAtual);
                rotulo.setForeground(corTextoAtual);
                rotulo.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
                return rotulo;
            }
        });
    }

    // A localização das capas continua usando as pastas do OneDrive já existentes.
    private File obterPastaOneDrive() {
        String caminho = System.getenv("OneDrive");
        if (caminho == null || caminho.trim().isEmpty()) {
            caminho = System.getenv("OneDriveConsumer");
        }
        if (caminho == null || caminho.trim().isEmpty()) {
            caminho = System.getenv("OneDriveCommercial");
        }
        if (caminho != null && !caminho.trim().isEmpty()) {
            File raizEncontrada = new File(caminho);
            if (new File(raizEncontrada, "CapaMusicaPlayIt").isDirectory()
                    || new File(raizEncontrada, "PlayPausePlayIt").isDirectory()) {
                return raizEncontrada;
            }
        }
        return new File(System.getProperty("user.home"), "OneDrive");
    }

    // Monta a interface em três áreas: identificação, biblioteca e controles de reprodução.
    private void organizarJanela() {
        getContentPane().setLayout(new BorderLayout(18, 18));
        ((JComponent) getContentPane()).setBorder(
                BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Cabeçalho com o nome do aplicativo, a faixa selecionada e a quantidade de músicas.
        painelSuperior = new JPanel(new BorderLayout(18, 0));
        JPanel identificacao = new JPanel(new GridLayout(0, 1, 0, 3));
        tituloAplicacao = new JLabel("PLAYIT");
        tituloAplicacao.setFont(new Font("Segoe UI", Font.BOLD, 23));
        subtituloAplicacao = new JLabel("SUA BIBLIOTECA MUSICAL");
        subtituloAplicacao.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        identificacao.add(tituloAplicacao);
        identificacao.add(subtituloAplicacao);

        musicaAtual.setFont(new Font("Segoe UI", Font.BOLD, 17));
        musicaAtual.setHorizontalAlignment(SwingConstants.CENTER);
        contadorMusicas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        painelSuperior.add(identificacao, BorderLayout.WEST);
        painelSuperior.add(musicaAtual, BorderLayout.CENTER);
        painelSuperior.add(contadorMusicas, BorderLayout.EAST);
        painelSuperior.setBorder(BorderFactory.createEmptyBorder(2, 4, 8, 4));

        // Área da capa: o botão fica abaixo da imagem e continua usando a pasta de capas atual.
        painelCapa = new JPanel(new BorderLayout(0, 16));
        painelCapa.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(corBordaAtual, 1, true),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        JLabel tituloCapa = new JLabel("TOCANDO AGORA", SwingConstants.CENTER);
        tituloCapa.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tituloCapa.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        capaMusica.setHorizontalAlignment(SwingConstants.CENTER);
        capaMusica.setVerticalAlignment(SwingConstants.CENTER);
        painelCapa.add(tituloCapa, BorderLayout.NORTH);
        painelCapa.add(capaMusica, BorderLayout.CENTER);
        painelCapa.add(botaoEscolherCapa, BorderLayout.SOUTH);
        painelCapa.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                ajustarCapaAoPainel();
            }
        });

        // Pesquisa e lista ficam reunidas em um cartão separado da capa.
        JPanel painelLista = new JPanel(new BorderLayout(0, 14));
        painelLista.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(corBordaAtual, 1, true),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));

        JPanel topoLista = new JPanel(new BorderLayout(0, 12));
        JPanel tituloLista = new JPanel(new BorderLayout());
        tituloBiblioteca = new JLabel("SUA BIBLIOTECA");
        tituloBiblioteca.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tituloLista.add(tituloBiblioteca, BorderLayout.WEST);

        JPanel painelBusca = new JPanel(new BorderLayout(10, 0));
        JLabel rotuloBusca = new JLabel("Pesquisar");
        rotuloBusca.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campoBusca.setToolTipText("Digite o nome de uma música");
        painelBusca.add(rotuloBusca, BorderLayout.WEST);
        painelBusca.add(campoBusca, BorderLayout.CENTER);
        painelBusca.add(botaoLimparBusca, BorderLayout.EAST);
        topoLista.add(tituloLista, BorderLayout.NORTH);
        topoLista.add(painelBusca, BorderLayout.CENTER);
        painelLista.add(topoLista, BorderLayout.NORTH);

        layoutConteudoLista = new CardLayout();
        painelConteudoLista = new JPanel(layoutConteudoLista);
        JScrollPane rolagemMusicas = new JScrollPane(listaMusicas);
        rolagemMusicas.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagemMusicas.getVerticalScrollBar().setUnitIncrement(16);
        painelConteudoLista.add(rolagemMusicas, "lista");

        JPanel painelVazio = new JPanel(new GridBagLayout());
        JPanel mensagemVazia = new JPanel(new GridLayout(0, 1, 0, 12));
        mensagemListaVazia = new JLabel("Sua lista de músicas está vazia.", SwingConstants.CENTER);
        mensagemListaVazia.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel instrucaoVazia = new JLabel(
                "Adicione arquivos MP3, WAV ou OGG para começar.", SwingConstants.CENTER);
        instrucaoVazia.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton botaoAdicionarVazio = new JButton("Adicionar a primeira música");
        botaoAdicionarVazio.addActionListener(e -> adicionarMusica());
        mensagemVazia.add(mensagemListaVazia);
        mensagemVazia.add(instrucaoVazia);
        mensagemVazia.add(botaoAdicionarVazio);
        painelVazio.add(mensagemVazia);
        painelConteudoLista.add(painelVazio, "vazio");
        painelLista.add(painelConteudoLista, BorderLayout.CENTER);

        // O divisor permite ajustar o espaço entre a capa e a biblioteca.
        JSplitPane painelCentral = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, painelCapa, painelLista);
        painelCentral.setResizeWeight(0.38);
        painelCentral.setContinuousLayout(true);
        painelCentral.setOneTouchExpandable(true);
        painelCentral.setDividerSize(10);
        painelCentral.setBorder(BorderFactory.createEmptyBorder());

        // A barra inferior mantém os comandos principais sempre juntos e fáceis de encontrar.
        painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        painelBotoes.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(corBordaAtual, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        painelBotoes.add(botaoAnterior);
        painelBotoes.add(botaoPlayPause);
        painelBotoes.add(botaoProxima);
        painelBotoes.add(botaoAdicionar);
        painelBotoes.add(botaoTema);

        add(painelSuperior, BorderLayout.NORTH);
        add(painelCentral, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);
        atualizarEstadoLista();
    }

    /*
     * Aqui conectamos os componentes às ações que eles devem executar.
     * A interface apenas reage ao clique; a lógica de cada operação fica nos métodos abaixo.
     */
    // Os ouvintes conectam os cliques e mudanças da lista aos métodos correspondentes.
    private void configurarEventos() {
        botaoPlayPause.addActionListener(e -> {
            if (listaMusicas.isSelectionEmpty()) {
                musicaAtual.setText("Selecione uma música primeiro");
                return;
            }

            tocando = !tocando;
            atualizarBotaoPlayPause();

            // Neste arquivo, o botão atualiza o estado visual.
            // A reprodução real depende da integração com a classe Tocador.
        });

        botaoAdicionar.addActionListener(e -> adicionarMusica());
        botaoEscolherCapa.addActionListener(e -> escolherCapa());
        botaoTema.addActionListener(e -> alternarTema());
        botaoLimparBusca.addActionListener(e -> {
            campoBusca.setText("");
            filtrarMusicas();
        });

        atualizarRendererLista();

        listaMusicas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                File selecionada = listaMusicas.getSelectedValue();
                if (selecionada != null) {
                    musicaAtual.setText(selecionada.getName());
                    mostrarCapaDaMusica(selecionada);
                }
            }
        });

        listaMusicas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && listaMusicas.getSelectedValue() != null) {
                    tocando = true;
                    atualizarBotaoPlayPause();
                    // O duplo clique seleciona a faixa; a reprodução real será ligada ao Tocador.
                }
            }
        });

        capaMusica.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                escolherCapa();
            }
        });

        campoBusca.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                filtrarMusicas();
            }
        });

        botaoProxima.addActionListener(e -> selecionarMusica(-1));
        botaoAnterior.addActionListener(e -> selecionarMusica(1));
    }

    // Abre o seletor de arquivos e adiciona a música escolhida à biblioteca do PlayIt.
    private void adicionarMusica() {
        JFileChooser seletor = new JFileChooser(pastaMusicas);
        seletor.setDialogTitle("Escolha uma música");
        seletor.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Arquivos de música", "mp3", "wav", "ogg"));

        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File escolhida = seletor.getSelectedFile();
        if (!ehArquivoDeMusica(escolhida)) {
            JOptionPane.showMessageDialog(this,
                    "Escolha um arquivo MP3, WAV ou OGG.");
            return;
        }

        try {
            File musicaSalva = copiarMusicaParaPasta(escolhida);
            if (!todasAsMusicas.contains(musicaSalva)) {
                todasAsMusicas.add(musicaSalva);
            }
            filtrarMusicas();
            listaMusicas.setSelectedValue(musicaSalva, true);
        } catch (java.io.IOException erro) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível adicionar a música: " + erro.getMessage());
        }
    }

    // Copia o arquivo selecionado para a pasta da biblioteca.
    // Se já existir outro arquivo com o mesmo nome, acrescentamos um número ao novo nome.
    private File copiarMusicaParaPasta(File escolhida) throws java.io.IOException {
        java.nio.file.Path origem = escolhida.toPath().toAbsolutePath().normalize();
        java.nio.file.Path destinoPasta = pastaMusicas.toPath().toAbsolutePath().normalize();

        if (origem.getParent().equals(destinoPasta)) {
            return escolhida;
        }

        String nome = escolhida.getName();
        int ponto = nome.lastIndexOf('.');
        String base = ponto > 0 ? nome.substring(0, ponto) : nome;
        String extensao = ponto > 0 ? nome.substring(ponto) : "";
        java.nio.file.Path destino = destinoPasta.resolve(nome);
        int numero = 2;

        while (java.nio.file.Files.exists(destino)) {
            destino = destinoPasta.resolve(base + " (" + numero + ")" + extensao);
            numero++;
        }

        java.nio.file.Files.copy(origem, destino);
        return destino.toFile();
    }

    // Lê os arquivos que já estão na pasta de músicas quando o PlayIt é aberto.
    private void carregarMusicasDaPasta() {
        File[] arquivos = pastaMusicas.listFiles();
        if (arquivos == null) {
            return;
        }

        for (File arquivo : arquivos) {
            if (arquivo.isFile() && ehArquivoDeMusica(arquivo)) {
                todasAsMusicas.add(arquivo);
                modeloMusicas.addElement(arquivo);
            }
        }
    }

    // Mantemos apenas os formatos que o seletor de músicas aceita.
    private boolean ehArquivoDeMusica(File arquivo) {
        String nome = arquivo.getName().toLowerCase();
        return nome.endsWith(".mp3")
                || nome.endsWith(".wav")
                || nome.endsWith(".ogg");
    }

    // Atualiza a lista conforme o texto digitado no campo de pesquisa.
    // A pesquisa filtra a lista sem apagar os arquivos da biblioteca original.
    private void filtrarMusicas() {
        String busca = campoBusca.getText().trim().toLowerCase(java.util.Locale.ROOT);
        modeloMusicas.clear();

        for (File musica : todasAsMusicas) {
            if (musica.getName().toLowerCase(java.util.Locale.ROOT).contains(busca)) {
                modeloMusicas.addElement(musica);
            }
        }
        atualizarEstadoLista();
    }

    // Alterna entre a lista de arquivos e a mensagem mostrada quando não há resultados.
    private void atualizarEstadoLista() {
        if (contadorMusicas != null && modeloMusicas != null) {
            contadorMusicas.setText(modeloMusicas.size() + " de "
                    + todasAsMusicas.size() + " músicas");
        }

        if (painelConteudoLista == null || modeloMusicas == null) {
            return;
        }

        if (modeloMusicas.isEmpty()) {
            if (mensagemListaVazia != null) {
                if (todasAsMusicas.isEmpty()) {
                    mensagemListaVazia.setText("Sua lista de músicas está vazia.");
                } else {
                    mensagemListaVazia.setText("Nenhuma música corresponde à busca.");
                }
            }
            layoutConteudoLista.show(painelConteudoLista, "vazio");
        } else {
            layoutConteudoLista.show(painelConteudoLista, "lista");
        }
    }

    // Usa a direção recebida para avançar ou voltar dentro da lista visível.
    private void selecionarMusica(int direcao) {
        if (modeloMusicas.isEmpty()) {
            return;
        }

        int indice = listaMusicas.getSelectedIndex();
        if (indice == -1) {
            indice = 0;
        } else {
            indice = (indice + direcao + modeloMusicas.size())
                    % modeloMusicas.size();
        }

        listaMusicas.setSelectedIndex(indice);
        listaMusicas.ensureIndexIsVisible(indice);
    }

    // A capa escolhida fica associada ao caminho da música selecionada.
    private void escolherCapa() {
        File musicaSelecionada = listaMusicas.getSelectedValue();
        if (musicaSelecionada == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma música antes de escolher a capa.");
            return;
        }

        JFileChooser seletor = new JFileChooser(pastaCapas);
        seletor.setDialogTitle("Escolha uma capa para esta música");
        seletor.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Imagens", "png", "jpg", "jpeg", "gif"));

        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File capaEscolhida = seletor.getSelectedFile();
        capasPorMusica.setProperty(
                musicaSelecionada.getAbsolutePath(), capaEscolhida.getAbsolutePath());
        salvarCapas();
        mostrarCapaDaMusica(musicaSelecionada);
    }

    // Recupera do arquivo de preferências as capas escolhidas anteriormente.
    private void carregarCapasSalvas() {
        if (!arquivoPreferenciasCapas.isFile()) {
            return;
        }

        try (java.io.FileInputStream entrada
                = new java.io.FileInputStream(arquivoPreferenciasCapas)) {
            capasPorMusica.load(entrada);
        } catch (java.io.IOException erro) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar as capas salvas.");
        }
    }

    // As associações são gravadas em um arquivo para continuar disponíveis na próxima execução.
    // Grava as escolhas em formato Properties, que é simples de carregar novamente.
    private void salvarCapas() {
        java.util.Properties arquivoParaSalvar = new java.util.Properties();

        for (String musica : capasPorMusica.stringPropertyNames()) {
            arquivoParaSalvar.setProperty(musica, capasPorMusica.getProperty(musica));
        }

        try (java.io.FileOutputStream saida
                = new java.io.FileOutputStream(arquivoPreferenciasCapas)) {
            arquivoParaSalvar.store(saida, "Capas personalizadas do PlayIt");
        } catch (java.io.IOException erro) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar a capa escolhida.");
        }
    }

    // Carrega a capa associada à faixa. Quando não existe uma capa personalizada,
    // usamos a imagem padrão para manter a área visual preenchida.
    private void mostrarCapaDaMusica(File musica) {
        String caminho = capasPorMusica.getProperty(musica.getAbsolutePath());
        if (caminho == null) {
            imagemCapaAtual = capaPadrao;
            ajustarCapaAoPainel();
            return;
        }

        File arquivoCapa = new File(caminho);
        if (arquivoCapa.isFile()) {
            imagemCapaAtual = new ImageIcon(arquivoCapa.getAbsolutePath());
        } else {
            imagemCapaAtual = capaPadrao;
        }
        ajustarCapaAoPainel();
    }

    // Redimensiona a imagem para caber na área disponível sem ocupar espaço demais.
    private void ajustarCapaAoPainel() {
        if (painelCapa == null || imagemCapaAtual == null) {
            return;
        }

        int largura = Math.max(1, painelCapa.getWidth() - 24);
        int altura = Math.max(1, painelCapa.getHeight() - 70);
        int lado = Math.max(1, Math.min(largura, altura));
        Image imagem = imagemCapaAtual.getImage().getScaledInstance(
                lado, lado, Image.SCALE_SMOOTH);
        capaMusica.setIcon(new ImageIcon(imagem));
    }

    // Primeiro procuramos os ícones nas pastas configuradas. Se não estiverem lá,
    // os métodos abaixo criam versões simples para que os botões continuem utilizáveis.
    private void carregarIconesPlayPause() {
        // Estes nomes seguem o padrão usado na pasta de ícones do PlayIt.
        File arquivoPlay = procurarImagem(pastaIcones, "play.png");
        File arquivoPause = procurarImagem(pastaIcones, "pause.png");

        // Mantemos uma segunda opção de nome para aceitar os arquivos alternativos.
        if (arquivoPlay == null) {
            arquivoPlay = procurarImagem(pastaIcones, "PlayPausePlayItPlay");
        }
        if (arquivoPause == null) {
            arquivoPause = procurarImagem(pastaIcones, "PlayPausePlayItPause");
        }

        iconePlay = carregarIconePlayPause(arquivoPlay, "/Play.png", true);
        iconePause = carregarIconePlayPause(arquivoPause, "/Pause.png", false);
    }

    private void atualizarBotaoPlayPause() {
        if (tocando) {
            botaoPlayPause.setText("Pause");
            botaoPlayPause.setIcon(iconePause);
        } else {
            botaoPlayPause.setText("Play");
            botaoPlayPause.setIcon(iconePlay);
        }
    }

    private ImageIcon carregarIconePlayPause(File arquivo, String recurso,
            boolean iconeDePlay) {
        java.net.URL imagemDoProjeto = getClass().getResource(recurso);
        if (imagemDoProjeto != null) {
            Image imagem = new ImageIcon(imagemDoProjeto).getImage()
                    .getScaledInstance(42, 42, Image.SCALE_SMOOTH);
            return new ImageIcon(imagem);
        }

        if (arquivo != null) {
            return criarIconeRedimensionado(arquivo, 42, 42);
        }

        return criarIconePlayPause(iconeDePlay);
    }

    private File procurarImagem(File pasta, String nomeSemExtensao) {
        String[] extensoes = {"png", "jpg", "jpeg", "gif"};
        for (String extensao : extensoes) {
            File imagem = new File(pasta,
                    nomeSemExtensao + "." + extensao);
            if (imagem.isFile()) {
                return imagem;
            }
        }
        return null;
    }

    private ImageIcon criarIconeRedimensionado(File arquivo, int largura, int altura) {
        Image imagem = new ImageIcon(arquivo.getAbsolutePath())
                .getImage().getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
        return new ImageIcon(imagem);
    }

    // Copia a capa padrão para a pasta de capas apenas quando ela ainda não existe.
    private void copiarCapaPadraoParaPasta() {
        File destino = new File(pastaCapas, "CapaPadraoPlayIt.png");
        if (destino.isFile()) {
            return;
        }

        try (java.io.InputStream imagem
                = getClass().getResourceAsStream("/CapaPadraoPlayIt.png")) {
            if (imagem != null) {
                java.nio.file.Files.copy(imagem, destino.toPath());
            }
        } catch (java.io.IOException erro) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível copiar a capa padrão para a pasta de capas.");
        }
    }

    // Tenta carregar a capa padrão salva na pasta de capas.
    // Se ela ainda não estiver lá, procura a imagem incluída nos recursos do projeto.
    private ImageIcon carregarCapaPadrao() {
        File imagemNaPasta = new File(pastaCapas, "CapaPadraoPlayIt.png");
        if (imagemNaPasta.isFile()) {
            return new ImageIcon(imagemNaPasta.getAbsolutePath());
        }

        java.net.URL imagemDoProjeto = getClass().getResource("/CapaPadraoPlayIt.png");
        if (imagemDoProjeto != null) {
            return new ImageIcon(imagemDoProjeto);
        }

        return new ImageIcon();
    }

    private ImageIcon criarIconePlayPause(boolean iconeDePlay) {
        java.awt.image.BufferedImage imagem = new java.awt.image.BufferedImage(
                36, 36, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D desenho = imagem.createGraphics();
        desenho.setColor(Color.WHITE);

        if (iconeDePlay) {
            int[] x = {10, 28, 10};
            int[] y = {6, 18, 30};
            desenho.fillPolygon(x, y, 3);
        } else {
            desenho.fillRect(9, 7, 7, 22);
            desenho.fillRect(20, 7, 7, 22);
        }

        desenho.dispose();
        return new ImageIcon(imagem);
    }

    /*
     * Método público para abrir a janela a partir de outra classe.
     * Assim, o código que inicia o projeto não precisa conhecer os detalhes da interface.
     */
    public static void abrirJanela() {
        Runnable tarefa = () -> {
            // O visual nativo é uma base; o tema preto ou branco é aplicado em seguida.
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception erro) {
                // Se o sistema não disponibilizar outro visual, seguimos com o padrão do Swing.
            }

            JanelaPlayIt janela = new JanelaPlayIt();
            janela.setExtendedState(JFrame.MAXIMIZED_BOTH);
            janela.setVisible(true);
        };

        // O Swing deve montar e atualizar a interface na fila própria de eventos.
        if (SwingUtilities.isEventDispatchThread()) {
            tarefa.run();
        } else {
            SwingUtilities.invokeLater(tarefa);
        }
    }

    /*
     * Ponto de entrada opcional desta classe.
     * Ele permite usar Run File no NetBeans sem depender de outra classe com main().
     */
    public static void main(String[] args) {
        abrirJanela();
    }
}
