package com.projeto;

// Imports: a lista de convidados da festa. Se faltar um, o compilador reclama na porta.
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Properties;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Janela principal do PlayIt.
 *
 * Aqui mora tudo: a interface, a biblioteca local e a ligação entre cada música e a sua capa.
 * É a classe que trabalha por todo mundo enquanto o resto do programa só olha de longe.
 *
 * Aviso honesto: o áudio de verdade ainda não toca. O botão Play faz cara de quem está
 * tocando, mas o motor de som ainda está de férias. Quando ele voltar, é só ligar aqui.
 *
 * Tudo numa classe só, como pedido: PainelCartao, BotaoPlayIt, IconePlayIt e TipoIcone
 * moram no final do arquivo, como inquilinos num prédio de um dono só.
 */
public class JanelaPlayIt extends JFrame {

    // O Java pede esse número, a gente dá o número, todo mundo fica em paz.
    private static final long serialVersionUID = 1L;

    // ---------------------------------------------------------------------------------
    // O elenco do espetáculo: todos os componentes que aparecem (ou fingem que aparecem)
    // ---------------------------------------------------------------------------------

    // Os textos. Cada um com a sua função e o seu drama.
    private JLabel musicaAtual;
    private JLabel capaMusica;
    private JLabel contadorMusicas;
    private JLabel mensagemListaVazia;
    private JLabel instrucaoListaVazia;
    private JLabel statusAtual;

    // Os botões. Todos orgulhosos de serem clicáveis.
    private BotaoPlayIt botaoPlayPause;
    private BotaoPlayIt botaoAnterior;
    private BotaoPlayIt botaoProxima;
    private BotaoPlayIt botaoAdicionar;
    private BotaoPlayIt botaoEscolherCapa;
    private BotaoPlayIt botaoLimparBusca;
    private BotaoPlayIt botaoTema;
    private BotaoPlayIt botaoAdicionarVazio;

    // A lista de músicas e o modelo que guarda o que ela mostra. A lista só desenha;
    // quem manda no conteúdo é o modelo (ela é o garçom, ele é a cozinha).
    private DefaultListModel<File> modeloMusicas;
    private JList<File> listaMusicas;
    private JTextField campoBusca;

    // Os painéis: as caixas onde a gente guarda as outras caixas.
    private JPanel painelConteudoLista;
    private CardLayout layoutConteudoLista;
    private JSplitPane divisoriaPrincipal;
    private PainelCartao painelCapa;
    private PainelCartao painelLista;
    private PainelCartao painelControles;

    // Os títulos fixos, que ficam lá em cima só pra dar um ar de aplicativo sério.
    private JLabel tituloAplicacao;
    private JLabel subtituloAplicacao;
    private JLabel tituloBiblioteca;

    // Os arquivos continuam separados: músicas em uma pasta própria e capas no OneDrive.
    // (Sim, a gente espalha as coisas em dois lugares. É organizado, juro.)
    private File pastaMusicas;
    private File pastaCapas;
    private File pastaIcones;
    private File arquivoPreferenciasCapas;

    // Todas as músicas que existem, e o caderninho que anota qual capa pertence a qual música.
    private final ArrayList<File> todasAsMusicas = new ArrayList<>();
    private final Properties capasPorMusica = new Properties();

    // A capa de reserva (para músicas sem capa) e a que está aparecendo agora.
    private ImageIcon capaPadrao;
    private ImageIcon imagemCapaAtual;

    // Dois interruptores: o player está "tocando"? O tema é o escuro? (Spoiler: sim, começa escuro.)
    private boolean tocando = false;
    private boolean temaEscuro = true;

    // ---------------------------------------------------------------------------------
    // As cores. Aqui o programa vira designer de interiores.
    // ---------------------------------------------------------------------------------

    // Paleta escura: carvão, grafite e vermelho para os comandos mais importantes.
    private static final Color FUNDO_ESCURO = new Color(13, 15, 20);
    private static final Color CARTAO_ESCURO = new Color(22, 25, 32);
    private static final Color SUPERFICIE_ESCURO = new Color(30, 34, 43);
    private static final Color BOTAO_ESCURO = new Color(43, 49, 61);
    private static final Color BOTAO_HOVER_ESCURO = new Color(59, 67, 82);
    private static final Color BOTAO_PRESSIONADO_ESCURO = new Color(34, 39, 49);
    private static final Color TEXTO_ESCURO = new Color(246, 247, 250);
    private static final Color TEXTO_SECUNDARIO_ESCURO = new Color(169, 177, 190);
    private static final Color SELECAO_ESCURO = new Color(91, 43, 59);
    private static final Color BORDA_ESCURO = new Color(48, 54, 66);

    // Paleta clara: superfícies brancas e cinzas, com texto escuro de alto contraste.
    // (Para quem gosta de ser acordado pela tela às três da manhã.)
    private static final Color FUNDO_CLARO = new Color(241, 243, 247);
    private static final Color CARTAO_CLARO = new Color(255, 255, 255);
    private static final Color SUPERFICIE_CLARO = new Color(247, 248, 251);
    private static final Color BOTAO_CLARO = new Color(231, 234, 240);
    private static final Color BOTAO_HOVER_CLARO = new Color(215, 220, 230);
    private static final Color BOTAO_PRESSIONADO_CLARO = new Color(201, 207, 219);
    private static final Color TEXTO_CLARO = new Color(30, 34, 43);
    private static final Color TEXTO_SECUNDARIO_CLARO = new Color(99, 107, 121);
    private static final Color SELECAO_CLARO = new Color(249, 220, 228);
    private static final Color BORDA_CLARO = new Color(220, 224, 232);

    // A cor de destaque permanece vermelha nos dois temas.
    // Vermelho: a cor de quem quer ser clicado primeiro.
    private static final Color DESTAQUE = new Color(190, 39, 66);
    private static final Color DESTAQUE_HOVER = new Color(211, 47, 76);
    private static final Color DESTAQUE_PRESSIONADO = new Color(153, 29, 52);
    private static final Color TEXTO_DESTAQUE = Color.WHITE;

    // As cores "da vez": copiam a paleta escura ou a clara, conforme o tema escolhido.
    // Ficam vazias até o aplicarTema() acordar e preencher.
    private Color corFundoAtual;
    private Color corCartaoAtual;
    private Color corSuperficieAtual;
    private Color corBotaoAtual;
    private Color corBotaoHoverAtual;
    private Color corBotaoPressionadoAtual;
    private Color corTextoAtual;
    private Color corTextoSecundarioAtual;
    private Color corSelecaoAtual;
    private Color corBordaAtual;

    // Os tipos de botão. Números simples, porque a gente não precisa de um enum só pra três coisas.
    private static final int BOTAO_SECUNDARIO = 0;
    private static final int BOTAO_PRINCIPAL = 1;
    private static final int BOTAO_DISCRETO = 2;

    // O construtor: o momento em que a janela nasce.
    // A ordem importa: criar os componentes, arrumar a bagunça, ligar os eventos e pintar.
    // Fazer em outra ordem é a receita clássica do NullPointerException.
    public JanelaPlayIt() {
        setTitle("PlayIt");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Menor que isso a interface começa a espremer tudo, e ninguém merece.
        setMinimumSize(new Dimension(1000, 680));
        setSize(1280, 820);
        setLocationRelativeTo(null);

        configurarIconeJanela();
        criarComponentes();
        organizarJanela();
        configurarEventos();
        aplicarTema();

        // Depois que a janela aparece de verdade, dá pra saber o tamanho real das coisas.
        // Antes disso, a divisória e a capa estariam só chutando.
        SwingUtilities.invokeLater(() -> {
            divisoriaPrincipal.setDividerLocation(0.55);
            ajustarCapaAoPainel();
        });
    }

    // Cria os componentes antes de montar os painéis, para evitar referências nulas.
    // (Não dá pra decorar a casa antes de comprar os móveis.)
    private void criarComponentes() {
        musicaAtual = new JLabel("Nenhuma música selecionada");
        statusAtual = new JLabel("ESCOLHA UMA FAIXA PARA COMEÇAR");
        capaMusica = new JLabel("Sua capa aparecerá aqui", SwingConstants.CENTER);
        contadorMusicas = new JLabel("0 faixas");

        // O tamanho da capa é fixo no layout: assim a imagem não "empurra" a divisória
        // e pode ser redimensionada livremente quando a janela muda de tamanho.
        // Sem isso, uma capa grandona empurrava tudo e a divisória ficava emburrada.
        capaMusica.setPreferredSize(new Dimension(480, 480));
        capaMusica.setMinimumSize(new Dimension(120, 120));

        // Os símbolos dos botões são desenhos vetoriais, não caracteres de uma fonte.
        // Assim eles não viram quadradinhos quando o Windows não tem determinado glifo.
        // (Quadradinho no lugar do ícone é o "erro 404" das fontes.)
        botaoPlayPause = new BotaoPlayIt("Reproduzir", BOTAO_PRINCIPAL);
        botaoPlayPause.setIcon(new IconePlayIt(TipoIcone.PLAY, 20));

        botaoAnterior = new BotaoPlayIt("Anterior", BOTAO_SECUNDARIO);
        botaoAnterior.setIcon(new IconePlayIt(TipoIcone.ANTERIOR, 18));

        botaoProxima = new BotaoPlayIt("Próxima", BOTAO_SECUNDARIO);
        botaoProxima.setIcon(new IconePlayIt(TipoIcone.PROXIMA, 18));

        botaoAdicionar = new BotaoPlayIt("Adicionar músicas", BOTAO_SECUNDARIO);
        botaoAdicionar.setIcon(new IconePlayIt(TipoIcone.ADICIONAR, 18));

        botaoEscolherCapa = new BotaoPlayIt("Escolher capa", BOTAO_SECUNDARIO);
        botaoEscolherCapa.setIcon(new IconePlayIt(TipoIcone.CAPA, 18));

        // Os dois botões "discretos" são os que não querem aparecer muito: limpar e trocar de tema.
        botaoLimparBusca = new BotaoPlayIt("Limpar", BOTAO_DISCRETO);
        botaoLimparBusca.setIcon(new IconePlayIt(TipoIcone.LIMPAR, 16));

        botaoTema = new BotaoPlayIt("Tema claro", BOTAO_DISCRETO);
        botaoTema.setIcon(new IconePlayIt(TipoIcone.SOL, 17));

        // A busca e a lista de músicas, com cada linha da lista medindo 54 pixels de altura.
        // Altura fixa: é mais rápido e ninguém precisa descobrir quantos pixels uma música merece.
        campoBusca = new JTextField();
        modeloMusicas = new DefaultListModel<>();
        listaMusicas = new JList<>(modeloMusicas);
        listaMusicas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaMusicas.setFixedCellHeight(54);

        // A biblioteca de músicas usa esta pasta. As pastas de capas permanecem no OneDrive.
        pastaMusicas = new File(System.getProperty("user.home"), "MusicasPlayIt");
        File pastaOneDrive = obterPastaOneDrive();
        pastaCapas = new File(pastaOneDrive, "CapaMusicaPlayIt");
        pastaIcones = new File(pastaOneDrive, "PlayPausePlayIt");
        arquivoPreferenciasCapas = new File(pastaCapas, "capas.properties");

        // Se a pasta ainda não existe, a gente cria. Se já existe, o mkdirs educadamente ignora.
        pastaMusicas.mkdirs();
        pastaCapas.mkdirs();
        pastaIcones.mkdirs();
        copiarCapaPadraoParaPasta();

        // Hora de lembrar o que já foi feito: carrega as capas salvas e as músicas da pasta.
        carregarCapasSalvas();
        carregarMusicasDaPasta();
        for (File musica : todasAsMusicas) {
            modeloMusicas.addElement(musica);
        }

        // A capa padrão entra em cena. Se por algum motivo ela falhar, o texto "PlayIt" segura a barra.
        capaPadrao = carregarCapaPadrao();
        imagemCapaAtual = capaPadrao;
        capaMusica.setIcon(capaPadrao);
        capaMusica.setText(capaPadrao == null || capaPadrao.getIconWidth() <= 0
                ? "PlayIt" : "");

        atualizarRendererLista();
        atualizarBotaoPlayPause();
    }

    // O Swing procura o ícone dentro de resources/imagens, usando o nome que você informou.
    // A extensão é testada porque o nome do arquivo pode variar entre PNG, JPG ou outro formato.
    // É um joguinho de adivinhação: a gente tenta todas até alguma responder.
    private void configurarIconeJanela() {
        String nomeBase = "/imagens/27846aeb-2f74-421b-81c0-29d4d62114c2";
        String[] extensoes = {
            "", ".png", ".PNG", ".jpg", ".JPG", ".jpeg", ".JPEG", ".gif", ".GIF", ".bmp", ".BMP"
        };
        URL recurso = null;

        // Bate em cada porta até alguém atender.
        for (String extensao : extensoes) {
            recurso = getClass().getResource(nomeBase + extensao);
            if (recurso != null) {
                break;
            }
        }

        // Plano B: o PlayIt.png solto na raiz dos recursos.
        if (recurso == null) {
            recurso = getClass().getResource("/PlayIt.png");
        }

        if (recurso != null) {
            // Achou! O Windows pede o ícone em vários tamanhos (barra de tarefas, Alt+Tab...),
            // então a gente entrega uma coleção completa, do pequenininho ao grandão.
            Image imagem = new ImageIcon(recurso).getImage();
            setIconImage(imagem);
            setIconImages(Arrays.asList(
                    imagem.getScaledInstance(16, 16, Image.SCALE_SMOOTH),
                    imagem.getScaledInstance(24, 24, Image.SCALE_SMOOTH),
                    imagem.getScaledInstance(32, 32, Image.SCALE_SMOOTH),
                    imagem.getScaledInstance(48, 48, Image.SCALE_SMOOTH),
                    imagem.getScaledInstance(64, 64, Image.SCALE_SMOOTH)));
        } else {
            // Não achou. A janela vai ficar com o ícone de xícara de café do Java. Triste, mas funcional.
            System.err.println("Ícone do PlayIt não encontrado em src/main/resources/imagens.");
        }
    }

    // A alternância troca a paleta inteira, sem recriar a janela nem perder a seleção.
    // É o "apagar a luz" do aplicativo.
    private void alternarTema() {
        temaEscuro = !temaEscuro;
        botaoTema.setText(temaEscuro ? "Tema claro" : "Tema escuro");
        botaoTema.setIcon(new IconePlayIt(
                temaEscuro ? TipoIcone.SOL : TipoIcone.LUA, 17));
        aplicarTema();
    }

    // Aqui a mágica acontece: escolhe as cores do tema atual e espalha por tudo.
    private void aplicarTema() {
        // Primeiro, o guarda-roupa: pega as cores do tema certo.
        corFundoAtual = temaEscuro ? FUNDO_ESCURO : FUNDO_CLARO;
        corCartaoAtual = temaEscuro ? CARTAO_ESCURO : CARTAO_CLARO;
        corSuperficieAtual = temaEscuro ? SUPERFICIE_ESCURO : SUPERFICIE_CLARO;
        corBotaoAtual = temaEscuro ? BOTAO_ESCURO : BOTAO_CLARO;
        corBotaoHoverAtual = temaEscuro ? BOTAO_HOVER_ESCURO : BOTAO_HOVER_CLARO;
        corBotaoPressionadoAtual = temaEscuro
                ? BOTAO_PRESSIONADO_ESCURO : BOTAO_PRESSIONADO_CLARO;
        corTextoAtual = temaEscuro ? TEXTO_ESCURO : TEXTO_CLARO;
        corTextoSecundarioAtual = temaEscuro
                ? TEXTO_SECUNDARIO_ESCURO : TEXTO_SECUNDARIO_CLARO;
        corSelecaoAtual = temaEscuro ? SELECAO_ESCURO : SELECAO_CLARO;
        corBordaAtual = temaEscuro ? BORDA_ESCURO : BORDA_CLARO;

        // Estes padrões também ajudam os diálogos do Swing a acompanhar o tema.
        // (Sem isso, uma janelinha branca de erro aparecia no meio do tema escuro, tipo um flash.)
        UIManager.put("Panel.background", corCartaoAtual);
        UIManager.put("Label.foreground", corTextoAtual);
        UIManager.put("Button.background", corBotaoAtual);
        UIManager.put("Button.foreground", corTextoAtual);
        UIManager.put("TextField.background", corSuperficieAtual);
        UIManager.put("TextField.foreground", corTextoAtual);
        UIManager.put("TextField.caretForeground", corTextoAtual);
        UIManager.put("List.background", corSuperficieAtual);
        UIManager.put("List.foreground", corTextoAtual);
        UIManager.put("List.selectionBackground", corSelecaoAtual);
        UIManager.put("List.selectionForeground", corTextoAtual);
        UIManager.put("OptionPane.background", corCartaoAtual);
        UIManager.put("OptionPane.messageForeground", corTextoAtual);

        // Agora a pintura em si: passa o rolo em todos os componentes da janela.
        aplicarCoresRecursivamente(this);
        getContentPane().setBackground(corFundoAtual);
        if (getContentPane() instanceof JComponent conteudo) {
            conteudo.setOpaque(true);
        }
        atualizarRendererLista();
        atualizarBotaoPlayPause();

        // Pede pro Swing refazer o layout e redesenhar. Sem isso, o tema só mudaria
        // quando você mexesse na janela, e isso ia parecer um bug.
        revalidate();
        repaint();
    }

    // Percorremos a árvore de componentes para aplicar as mesmas cores em todas as áreas.
    // É um pintor que não pula parede: entra em cada componente e depois em todos os filhos dele.
    private void aplicarCoresRecursivamente(Component componente) {
        if (componente instanceof BotaoPlayIt botao) {
            // Os nossos botões sabem se pintar sozinhos; só precisam receber a paleta.
            botao.atualizarPaleta(
                    corBotaoAtual, corBotaoHoverAtual, corBotaoPressionadoAtual,
                    corTextoAtual, DESTAQUE, DESTAQUE_HOVER,
                    DESTAQUE_PRESSIONADO, TEXTO_DESTAQUE);
        } else if (componente instanceof JButton botao) {
            // Caso um botão comum seja adicionado depois, também garantimos contraste.
            // (Botão cinza com letra cinza é arte abstrata, não interface.)
            botao.setUI(new BasicButtonUI());
            botao.setBackground(corBotaoAtual);
            botao.setForeground(corTextoAtual);
            botao.setOpaque(true);
            botao.setContentAreaFilled(true);
            botao.setFocusPainted(false);
        } else if (componente instanceof JTextField campo) {
            // O campo de busca ganha fonte, cores e uma borda arredondada com respiro por dentro.
            campo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            campo.setBackground(corSuperficieAtual);
            campo.setForeground(corTextoAtual);
            campo.setCaretColor(corTextoAtual);
            campo.setSelectionColor(corSelecaoAtual);
            campo.setSelectedTextColor(corTextoAtual);
            campo.setOpaque(true);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(corBordaAtual, 1, true),
                    BorderFactory.createEmptyBorder(10, 13, 10, 13)));
        } else if (componente instanceof JList<?> lista) {
            // A lista de músicas também entra no esquema de cores.
            lista.setBackground(corSuperficieAtual);
            lista.setForeground(corTextoAtual);
            lista.setSelectionBackground(corSelecaoAtual);
            lista.setSelectionForeground(corTextoAtual);
            lista.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        } else if (componente instanceof JLabel rotulo) {
            // Texto normal ou texto "baixinho"? Quem decide é a etiqueta marcada
            // lá em marcarComoSecundario().
            boolean secundario = Boolean.TRUE.equals(
                    ((JComponent) rotulo).getClientProperty("playit-secundario"));
            rotulo.setForeground(secundario ? corTextoSecundarioAtual : corTextoAtual);
        } else if (componente instanceof PainelCartao cartao) {
            cartao.setCores(corCartaoAtual, corBordaAtual);
        } else if (componente instanceof JScrollPane rolagem) {
            // A barra de rolagem fica sem borda e transparente, só o conteúdo importa.
            rolagem.setOpaque(false);
            rolagem.getViewport().setBackground(corSuperficieAtual);
            rolagem.setBorder(BorderFactory.createEmptyBorder());
        } else if (componente instanceof JViewport viewport) {
            viewport.setBackground(corSuperficieAtual);
            viewport.setOpaque(true);
        } else if (componente instanceof JSplitPane divisoria) {
            divisoria.setBackground(corFundoAtual);
            divisoria.setBorder(BorderFactory.createEmptyBorder());
            divisoria.setDividerSize(12);
        } else if (componente instanceof JPanel painel) {
            // Painel comum vira transparente, deixando o cartão de trás aparecer.
            painel.setOpaque(false);
        }

        // E agora a recursão: se esse componente guarda outros componentes, a gente entra e repete tudo.
        if (componente instanceof Container container) {
            for (Component filho : container.getComponents()) {
                aplicarCoresRecursivamente(filho);
            }
        }
    }

    // O renderer desenha cada faixa como uma linha própria, com seleção adaptada ao tema.
    // Pensa nele como o cara que decide a "cara" de cada linha da lista.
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

                // Cada linha mostra o nome do arquivo e uma notinha musical ao lado.
                if (valor instanceof File arquivo) {
                    rotulo.setText(arquivo.getName());
                    rotulo.setIcon(new IconePlayIt(TipoIcone.MUSICA, 18));
                    rotulo.setIconTextGap(13);
                }

                // Linha selecionada ganha destaque; as outras ficam na moita.
                rotulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                rotulo.setOpaque(true);
                rotulo.setBackground(selecionado ? corSelecaoAtual : corSuperficieAtual);
                rotulo.setForeground(corTextoAtual);

                // Uma linha fininha embaixo de cada item e um respiro nas laterais.
                rotulo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0,
                                selecionado ? corSelecaoAtual : corBordaAtual),
                        BorderFactory.createEmptyBorder(8, 13, 8, 13)));
                return rotulo;
            }
        });
    }

    // Monta a janela em três áreas: cabeçalho, conteúdo principal e controles.
    // Parece um sanduíche: pão em cima, recheio no meio, pão embaixo.
    private void organizarJanela() {
        getContentPane().setLayout(new BorderLayout(18, 18));
        ((JComponent) getContentPane()).setBorder(
                BorderFactory.createEmptyBorder(20, 22, 18, 22));

        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarAreaPrincipal(), BorderLayout.CENTER);
        add(criarBarraControles(), BorderLayout.SOUTH);

        atualizarEstadoLista();
    }

    // O cabeçalho identifica o aplicativo, mostra a faixa selecionada e oferece o tema.
    // É o crachá da janela.
    private JPanel criarCabecalho() {
        JPanel cabecalho = painelTransparente(new BorderLayout(20, 0));
        JPanel identificacao = painelTransparente(new GridLayout(0, 1, 0, 3));

        // Lado esquerdo: nome do app em letras grandes e um subtítulo discreto.
        tituloAplicacao = new JLabel("PLAYIT");
        tituloAplicacao.setFont(new Font("Segoe UI", Font.BOLD, 25));
        subtituloAplicacao = new JLabel("SUA BIBLIOTECA MUSICAL");
        subtituloAplicacao.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        marcarComoSecundario(subtituloAplicacao);

        identificacao.add(tituloAplicacao);
        identificacao.add(subtituloAplicacao);

        // Centro: o status (pequenininho) e o nome da música (grandão), um em cima do outro.
        JPanel faixa = painelTransparente(new GridLayout(0, 1, 0, 4));
        statusAtual.setHorizontalAlignment(SwingConstants.CENTER);
        statusAtual.setFont(new Font("Segoe UI", Font.BOLD, 10));
        marcarComoSecundario(statusAtual);
        musicaAtual.setHorizontalAlignment(SwingConstants.CENTER);
        musicaAtual.setFont(new Font("Segoe UI", Font.BOLD, 17));
        musicaAtual.setText("Nenhuma música selecionada");
        faixa.add(statusAtual);
        faixa.add(musicaAtual);

        // Lado direito: o contador de faixas e o botão do tema.
        JPanel ladoDireito = painelTransparente(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        contadorMusicas.setFont(new Font("Segoe UI", Font.BOLD, 12));
        marcarComoSecundario(contadorMusicas);
        botaoTema.setPreferredSize(new Dimension(158, 44));
        ladoDireito.add(contadorMusicas);
        ladoDireito.add(botaoTema);

        // Junta os três pedaços: esquerda, centro e direita.
        cabecalho.add(identificacao, BorderLayout.WEST);
        cabecalho.add(faixa, BorderLayout.CENTER);
        cabecalho.add(ladoDireito, BorderLayout.EAST);
        cabecalho.setBorder(BorderFactory.createEmptyBorder(0, 2, 4, 2));
        return cabecalho;
    }

    // A área central separa visualmente o álbum da lista de músicas.
    // Esquerda: o disco. Direita: a estante de discos.
    private JSplitPane criarAreaPrincipal() {
        painelCapa = new PainelCartao(new BorderLayout(0, 16));
        painelCapa.setBorder(BorderFactory.createEmptyBorder(20, 20, 18, 20));

        JLabel tituloCapa = new JLabel("TOCANDO AGORA", SwingConstants.CENTER);
        tituloCapa.setFont(new Font("Segoe UI", Font.BOLD, 12));
        marcarComoSecundario(tituloCapa);

        capaMusica.setHorizontalAlignment(SwingConstants.CENTER);
        capaMusica.setVerticalAlignment(SwingConstants.CENTER);
        capaMusica.setFont(new Font("Segoe UI", Font.BOLD, 22));

        // O cartão da capa: título em cima, a imagem no meio e o botão de trocar a capa embaixo.
        painelCapa.add(tituloCapa, BorderLayout.NORTH);
        painelCapa.add(capaMusica, BorderLayout.CENTER);
        painelCapa.add(botaoEscolherCapa, BorderLayout.SOUTH);

        // O ouvinte fica na própria capa: ela já tem o tamanho novo quando o evento chega.
        // (Escutar o painel de fora dava um atraso: a imagem se ajustava ao tamanho velho. Constrangedor.)
        capaMusica.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ajustarCapaAoPainel();
            }
        });

        // O outro cartão, o da biblioteca: topo com busca e, no meio, a lista (ou a tela de "vazio").
        painelLista = new PainelCartao(new BorderLayout(0, 16));
        painelLista.setBorder(BorderFactory.createEmptyBorder(20, 20, 18, 20));
        painelLista.add(criarTopoBiblioteca(), BorderLayout.NORTH);
        painelLista.add(criarConteudoBiblioteca(), BorderLayout.CENTER);

        // E aqui os dois cartões viram vizinhos separados por uma divisória arrastável.
        divisoriaPrincipal = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, painelCapa, painelLista);
        divisoriaPrincipal.setResizeWeight(0.40);
        divisoriaPrincipal.setContinuousLayout(true);
        divisoriaPrincipal.setOneTouchExpandable(false);
        divisoriaPrincipal.setDividerSize(12);
        divisoriaPrincipal.setBorder(BorderFactory.createEmptyBorder());
        divisoriaPrincipal.setOpaque(false);
        return divisoriaPrincipal;
    }

    // O topo da biblioteca agrupa o título e a pesquisa para não desperdiçar espaço.
    private JPanel criarTopoBiblioteca() {
        JPanel topo = painelTransparente(new BorderLayout(0, 14));

        // Primeira linha: o título à esquerda e uma dica discreta à direita.
        JPanel titulo = painelTransparente(new BorderLayout());
        tituloBiblioteca = new JLabel("SUA BIBLIOTECA");
        tituloBiblioteca.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titulo.add(tituloBiblioteca, BorderLayout.WEST);

        JLabel dica = new JLabel("Encontre uma faixa pelo nome");
        dica.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        marcarComoSecundario(dica);
        titulo.add(dica, BorderLayout.EAST);

        // Segunda linha: o rótulo "Pesquisar", o campo de busca esticável e o botão de limpar.
        JPanel busca = painelTransparente(new BorderLayout(10, 0));
        JLabel rotuloBusca = new JLabel("Pesquisar");
        rotuloBusca.setFont(new Font("Segoe UI", Font.BOLD, 12));
        campoBusca.setToolTipText("Digite o nome de uma música");
        campoBusca.setPreferredSize(new Dimension(180, 44));
        busca.add(rotuloBusca, BorderLayout.WEST);
        busca.add(campoBusca, BorderLayout.CENTER);
        busca.add(botaoLimparBusca, BorderLayout.EAST);

        topo.add(titulo, BorderLayout.NORTH);
        topo.add(busca, BorderLayout.CENTER);
        return topo;
    }

    // A lista e o estado vazio compartilham o mesmo espaço e alternam quando necessário.
    // É um CardLayout: duas telas empilhadas, só uma aparece de cada vez, tipo dois atores
    // dividindo o mesmo camarim.
    private JPanel criarConteudoBiblioteca() {
        layoutConteudoLista = new CardLayout();
        painelConteudoLista = painelTransparente(layoutConteudoLista);

        // Tela 1, "lista": a lista de músicas dentro de uma área rolável.
        // Sem barra de rolagem horizontal: nome de música comprida que se vire.
        JScrollPane rolagem = new JScrollPane(listaMusicas);
        rolagem.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.getVerticalScrollBar().setUnitIncrement(18);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(true);
        painelConteudoLista.add(rolagem, "lista");

        // Tela 2, "vazio": o que aparece quando não há nada pra mostrar.
        JPanel painelVazio = painelTransparente(new GridBagLayout());
        JPanel mensagem = painelTransparente(new GridLayout(0, 1, 0, 12));

        // O símbolo vazio também é desenhado por nós, sem depender de fontes especiais.
        // É aquela notinha musical que já deu tanto trabalho. Agora ela está no lugar certo.
        JLabel simbolo = new JLabel(new IconePlayIt(TipoIcone.MUSICA, 48));
        simbolo.setHorizontalAlignment(SwingConstants.CENTER);
        simbolo.setForeground(DESTAQUE);

        mensagemListaVazia = new JLabel(
                "Sua biblioteca está esperando por música.", SwingConstants.CENTER);
        mensagemListaVazia.setFont(new Font("Segoe UI", Font.BOLD, 16));

        instrucaoListaVazia = new JLabel(
                "Adicione arquivos MP3, WAV ou OGG para começar.", SwingConstants.CENTER);
        instrucaoListaVazia.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        marcarComoSecundario(instrucaoListaVazia);

        // O botão vermelhão que convida o usuário a começar a festa.
        botaoAdicionarVazio = new BotaoPlayIt("Adicionar primeira música", BOTAO_PRINCIPAL);
        botaoAdicionarVazio.setIcon(new IconePlayIt(TipoIcone.ADICIONAR, 18));
        botaoAdicionarVazio.setPreferredSize(new Dimension(260, 48));
        botaoAdicionarVazio.addActionListener(e -> adicionarMusica());

        mensagem.add(simbolo);
        mensagem.add(mensagemListaVazia);
        mensagem.add(instrucaoListaVazia);
        mensagem.add(botaoAdicionarVazio);
        painelVazio.add(mensagem);

        painelConteudoLista.add(painelVazio, "vazio");
        return painelConteudoLista;
    }

    // Os controles ficam numa barra independente, com o comando de reprodução em destaque.
    // O "painel de comando da nave".
    private JPanel criarBarraControles() {
        painelControles = new PainelCartao(new BorderLayout());
        painelControles.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        // Esquerda: um título pequeno e uma frasezinha motivacional.
        JPanel ladoEsquerdo = painelTransparente(new GridLayout(0, 1, 0, 3));
        JLabel titulo = new JLabel("CONTROLES");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 10));
        marcarComoSecundario(titulo);
        JLabel subtitulo = new JLabel("Sua música, no seu ritmo");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        marcarComoSecundario(subtitulo);
        ladoEsquerdo.add(titulo);
        ladoEsquerdo.add(subtitulo);

        // Centro: os botões de verdade. O Play é maior (54 contra 48) porque é o astro do show.
        JPanel comandos = painelTransparente(new FlowLayout(FlowLayout.CENTER, 10, 0));
        botaoAnterior.setPreferredSize(new Dimension(142, 48));
        botaoPlayPause.setPreferredSize(new Dimension(178, 54));
        botaoProxima.setPreferredSize(new Dimension(142, 48));
        botaoAdicionar.setPreferredSize(new Dimension(190, 48));
        comandos.add(botaoAnterior);
        comandos.add(botaoPlayPause);
        comandos.add(botaoProxima);
        comandos.add(botaoAdicionar);

        // Direita: a assinatura da casa.
        JLabel marca = new JLabel("PLAYIT  |  PLAYER");
        marca.setFont(new Font("Segoe UI", Font.BOLD, 10));
        marcarComoSecundario(marca);

        painelControles.add(ladoEsquerdo, BorderLayout.WEST);
        painelControles.add(comandos, BorderLayout.CENTER);
        painelControles.add(marca, BorderLayout.EAST);
        return painelControles;
    }

    // Painel invisível: faz a arrumação sem aparecer. O mordomo da interface.
    private JPanel painelTransparente(LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setOpaque(false);
        return painel;
    }

    // Marca um texto como "secundário": aquele que fala baixinho, em cinza, sem querer chamar atenção.
    // A marca é uma etiqueta invisível que o aplicarCoresRecursivamente lê depois.
    private void marcarComoSecundario(JLabel rotulo) {
        rotulo.putClientProperty("playit-secundario", Boolean.TRUE);
        rotulo.setForeground(corTextoSecundarioAtual == null
                ? TEXTO_SECUNDARIO_ESCURO : corTextoSecundarioAtual);
    }

    // O OneDrive é usado apenas para capas e ícones, não para a biblioteca de músicas.
    // Aqui a gente tenta descobrir onde ele mora, porque cada Windows esconde em um canto diferente.
    private File obterPastaOneDrive() {
        // Três variáveis de ambiente possíveis, da mais comum à mais exótica.
        String caminho = System.getenv("OneDrive");
        if (caminho == null || caminho.trim().isEmpty()) {
            caminho = System.getenv("OneDriveConsumer");
        }
        if (caminho == null || caminho.trim().isEmpty()) {
            caminho = System.getenv("OneDriveCommercial");
        }

        // Se alguma respondeu e a pasta tem as nossas subpastas, achamos a casa certa.
        if (caminho != null && !caminho.trim().isEmpty()) {
            File raiz = new File(caminho);
            if (new File(raiz, "CapaMusicaPlayIt").isDirectory()
                    || new File(raiz, "PlayPausePlayIt").isDirectory()) {
                return raiz;
            }
        }
        // Plano B: chuta que o OneDrive está dentro da pasta do usuário. Na maioria das vezes, acerta.
        return new File(System.getProperty("user.home"), "OneDrive");
    }

    // Os botões já nascem com eventos definidos aqui, mantendo o restante da interface mais limpo.
    // É a hora de ensinar cada botão o que fazer quando alguém clicar nele.
    private void configurarEventos() {
        botaoPlayPause.addActionListener(e -> alternarReproducaoVisual());
        botaoAdicionar.addActionListener(e -> adicionarMusica());
        botaoEscolherCapa.addActionListener(e -> escolherCapa());
        botaoTema.addActionListener(e -> alternarTema());
        botaoLimparBusca.addActionListener(e -> campoBusca.setText(""));
        botaoProxima.addActionListener(e -> selecionarMusica(1));
        botaoAnterior.addActionListener(e -> selecionarMusica(-1));

        // A pesquisa atualiza a lista enquanto o usuário digita.
        // Os três métodos fazem a mesma coisa, mas o Java exige todos. Burocracia.
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarMusicas();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarMusicas();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarMusicas();
            }
        });

        // Quando uma faixa é escolhida: atualiza o título, o status e a capa, e libera o botão de capa.
        // O "getValueIsAdjusting" evita que a gente reaja duas vezes ao mesmo clique.
        listaMusicas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                File selecionada = listaMusicas.getSelectedValue();
                if (selecionada != null) {
                    musicaAtual.setText(selecionada.getName());
                    statusAtual.setText("FAIXA SELECIONADA");
                    mostrarCapaDaMusica(selecionada);
                    botaoEscolherCapa.setEnabled(true);
                } else {
                    botaoEscolherCapa.setEnabled(false);
                }
            }
        });

        // Clique duplo numa faixa: o app entende como "toca isso aí".
        listaMusicas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && listaMusicas.getSelectedValue() != null) {
                    tocando = true;
                    atualizarBotaoPlayPause();
                    statusAtual.setText("PRONTO PARA REPRODUZIR");
                }
            }
        });

        // Clicar na própria capa também abre o seletor de imagem. Atalho para os apressados.
        capaMusica.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                escolherCapa();
            }
        });

        // Começa desativado: sem música escolhida, não há capa pra trocar.
        botaoEscolherCapa.setEnabled(false);
    }

    // Esta versão mantém a indicação visual de Play/Pause; o motor de áudio será integrado depois.
    // Por enquanto é teatro: o botão muda de cara, mas nenhuma música sai do alto-falante.
    private void alternarReproducaoVisual() {
        // Sem música selecionada, não tem o que tocar (nem fingir que toca).
        if (listaMusicas.isSelectionEmpty()) {
            musicaAtual.setText("Selecione uma música primeiro");
            statusAtual.setText("NENHUMA FAIXA SELECIONADA");
            return;
        }

        // Liga e desliga o interruptor de "tocando".
        tocando = !tocando;
        atualizarBotaoPlayPause();
        statusAtual.setText(tocando ? "REPRODUÇÃO SOLICITADA" : "REPRODUÇÃO PAUSADA");
    }

    // Troca o texto e o ícone do botão principal: Play quando parado, Pause quando tocando.
    private void atualizarBotaoPlayPause() {
        if (botaoPlayPause == null) {
            return;
        }
        botaoPlayPause.setText(tocando ? "Pausar" : "Reproduzir");
        botaoPlayPause.setIcon(new IconePlayIt(
                tocando ? TipoIcone.PAUSAR : TipoIcone.PLAY, 20));
    }

    // Abre o seletor e copia a faixa para a biblioteca local do PlayIt.
    // O arquivo original fica onde está; a gente trabalha numa cópia, como bons paranoicos.
    private void adicionarMusica() {
        JFileChooser seletor = new JFileChooser(pastaMusicas);
        seletor.setDialogTitle("Adicionar música à biblioteca");
        seletor.setFileSelectionMode(JFileChooser.FILES_ONLY);
        seletor.setMultiSelectionEnabled(true);
        seletor.setFileFilter(new FileNameExtensionFilter(
                "Arquivos de música (MP3, WAV e OGG)", "mp3", "wav", "ogg"));

        // Se o usuário se arrependeu e fechou a janela, a gente sai de fininho.
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        // Alguns sistemas devolvem a lista vazia mesmo com um arquivo escolhido.
        // O plano B pega o arquivo único.
        File[] escolhidas = seletor.getSelectedFiles();
        if (escolhidas == null || escolhidas.length == 0) {
            escolhidas = new File[]{seletor.getSelectedFile()};
        }

        int adicionadas = 0;
        try {
            for (File escolhida : escolhidas) {
                // Só aceita música de verdade. Foto de gato com extensão trocada não passa.
                if (escolhida == null || !ehArquivoDeMusica(escolhida)) {
                    continue;
                }

                // Copia para a pasta do PlayIt e só conta como "nova" se ainda não estava na lista.
                File musicaSalva = copiarMusicaParaPasta(escolhida);
                if (!contemArquivo(musicaSalva)) {
                    todasAsMusicas.add(musicaSalva);
                    adicionadas++;
                }
            }

            // Reordena em ordem alfabética e refaz a lista visível.
            ordenarMusicas();
            filtrarMusicas();

            // Avisa quantas entraram, no singular ou no plural, que a gente tem educação.
            if (adicionadas == 1) {
                statusAtual.setText("1 FAIXA ADICIONADA");
            } else if (adicionadas > 1) {
                statusAtual.setText(adicionadas + " FAIXAS ADICIONADAS");
            } else {
                statusAtual.setText("NENHUMA FAIXA NOVA ADICIONADA");
            }
        } catch (IOException erro) {
            // Algo deu errado na cópia (disco cheio, permissão negada, gremlin...).
            // Melhor avisar do que fingir que deu certo.
            JOptionPane.showMessageDialog(this,
                    "Não foi possível adicionar a música:\n" + erro.getMessage(),
                    "Erro ao adicionar", JOptionPane.ERROR_MESSAGE);
        }
    }

    // O porteiro: só deixa passar arquivo que existe e termina em .mp3, .wav ou .ogg.
    private boolean ehArquivoDeMusica(File arquivo) {
        String nome = arquivo.getName().toLowerCase(Locale.ROOT);
        return arquivo.isFile()
                && (nome.endsWith(".mp3") || nome.endsWith(".wav") || nome.endsWith(".ogg"));
    }

    // Pergunta se a música já está na lista, para não aparecer duplicada.
    private boolean contemArquivo(File arquivo) {
        for (File musica : todasAsMusicas) {
            if (musica.equals(arquivo)) {
                return true;
            }
        }
        return false;
    }

    // Ordem alfabética, sem ligar para maiúscula ou minúscula (o "b" não é melhor que o "B").
    private void ordenarMusicas() {
        todasAsMusicas.sort(Comparator.comparing(
                (File arquivo) -> arquivo.getName().toLowerCase(Locale.ROOT)));
    }

    // Copia a faixa para a pasta da biblioteca; se já existir uma igual, reaproveita a cópia.
    private File copiarMusicaParaPasta(File origem) throws IOException {
        pastaMusicas.mkdirs();
        File destino = new File(pastaMusicas, origem.getName());

        if (destino.exists()) {
            // Já tem um arquivo com esse nome. É o mesmo arquivo (ou um idêntico em tamanho)?
            // Então não precisa copiar de novo, a gente já tem.
            boolean mesmoArquivo = destino.getCanonicalFile().equals(origem.getCanonicalFile());
            if (mesmoArquivo || destino.length() == origem.length()) {
                return destino;
            }
            // Nome igual, conteúdo diferente: inventa um nome novo pra ninguém perder música.
            destino = criarNomeLivre(destino);
        }

        Files.copy(origem.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }

    // Gera "nome (2).mp3", "nome (3).mp3"... quando já existe outra faixa diferente com o mesmo nome.
    // É o mesmo truque do Windows quando você baixa o mesmo arquivo pela quinta vez.
    private File criarNomeLivre(File arquivo) {
        String nome = arquivo.getName();
        int ponto = nome.lastIndexOf('.');
        String base = ponto > 0 ? nome.substring(0, ponto) : nome;
        String extensao = ponto > 0 ? nome.substring(ponto) : "";

        // Vai subindo o número até achar um nome que ninguém usou.
        int contador = 2;
        File candidato;
        do {
            candidato = new File(arquivo.getParentFile(), base + " (" + contador + ")" + extensao);
            contador++;
        } while (candidato.exists());
        return candidato;
    }

    // Na abertura do programa: lê a pasta de músicas e lista tudo que for música de verdade.
    private void carregarMusicasDaPasta() {
        todasAsMusicas.clear();
        File[] arquivos = pastaMusicas.listFiles();
        // listFiles pode devolver null se a pasta sumiu. Então a gente verifica antes de confiar.
        if (arquivos != null) {
            for (File arquivo : arquivos) {
                if (ehArquivoDeMusica(arquivo)) {
                    todasAsMusicas.add(arquivo);
                }
            }
        }
        ordenarMusicas();
    }

    // Mostra só as faixas que combinam com o texto digitado, mantendo a seleção quando possível.
    // Funciona como o "Ctrl+F" da biblioteca.
    private void filtrarMusicas() {
        String termo = campoBusca.getText().trim().toLowerCase(Locale.ROOT);
        File selecionada = listaMusicas.getSelectedValue();

        // Esvazia a lista e preenche de novo só com quem passa no filtro.
        // Campo vazio = todo mundo passa.
        modeloMusicas.clear();
        for (File musica : todasAsMusicas) {
            if (termo.isEmpty() || musica.getName().toLowerCase(Locale.ROOT).contains(termo)) {
                modeloMusicas.addElement(musica);
            }
        }

        // Se a música que estava selecionada continua na lista, a gente devolve a seleção.
        // Ninguém gosta de perder o lugar na fila.
        if (selecionada != null && modeloMusicas.contains(selecionada)) {
            listaMusicas.setSelectedValue(selecionada, true);
        }
        atualizarEstadoLista();
    }

    // Atualiza o contador e escolhe entre a lista e a mensagem de biblioteca vazia.
    private void atualizarEstadoLista() {
        // Se a janela ainda está sendo montada, não tem o que atualizar.
        if (modeloMusicas == null || layoutConteudoLista == null) {
            return;
        }

        int total = todasAsMusicas.size();
        int visiveis = modeloMusicas.getSize();
        boolean buscando = campoBusca != null && !campoBusca.getText().trim().isEmpty();
        String palavra = total == 1 ? " faixa" : " faixas";

        // Buscando: "2 de 10 faixas". Sem busca: "10 faixas". Matemática simples e bem-educada.
        contadorMusicas.setText(buscando
                ? visiveis + " de " + total + palavra : total + palavra);

        // Tem música pra mostrar? Então mostra a lista e vai tomar um café.
        if (visiveis > 0) {
            layoutConteudoLista.show(painelConteudoLista, "lista");
            return;
        }

        // Sem música visível. Mas por quê? A biblioteca está vazia mesmo, ou a busca não achou nada?
        // Cada caso merece a sua própria mensagem.
        if (total == 0) {
            mensagemListaVazia.setText("Sua biblioteca está esperando por música.");
            instrucaoListaVazia.setText("Adicione arquivos MP3, WAV ou OGG para começar.");
            botaoAdicionarVazio.setVisible(true);
        } else {
            mensagemListaVazia.setText("Nenhuma faixa encontrada.");
            instrucaoListaVazia.setText("Tente pesquisar por outro nome.");
            botaoAdicionarVazio.setVisible(false);
        }
        layoutConteudoLista.show(painelConteudoLista, "vazio");
    }

    // Os botões Próxima e Anterior andam pela lista visível, voltando ao início/fim se preciso.
    // A lista é circular: passou do fim, volta pro começo, como disco em loop.
    private void selecionarMusica(int passo) {
        int quantidade = modeloMusicas.getSize();
        // Lista vazia: não há para onde ir.
        if (quantidade == 0) {
            return;
        }

        int indice = listaMusicas.getSelectedIndex();
        if (indice < 0) {
            // Nada selecionado ainda: "Próxima" começa do primeiro, "Anterior" começa do último.
            indice = passo > 0 ? 0 : quantidade - 1;
        } else {
            // O "+ quantidade" evita índice negativo quando a gente volta do começo.
            indice = (indice + passo + quantidade) % quantidade;
        }

        listaMusicas.setSelectedIndex(indice);
        listaMusicas.ensureIndexIsVisible(indice);
    }

    // ---------------------------------------------------------------------------------
    // Capas: a parte do programa que cuida da estética dos discos
    // ---------------------------------------------------------------------------------

    // Lê o caderninho de capas salvas. Se o arquivo não existe, é a primeira vez e tá tudo bem.
    private void carregarCapasSalvas() {
        if (arquivoPreferenciasCapas == null || !arquivoPreferenciasCapas.isFile()) {
            return;
        }
        // UTF-8 de propósito, para os acentos dos nomes de música não virarem hieróglifos.
        try (Reader leitor = new InputStreamReader(
                new FileInputStream(arquivoPreferenciasCapas), StandardCharsets.UTF_8)) {
            capasPorMusica.load(leitor);
        } catch (IOException erro) {
            System.err.println("Não foi possível ler as capas salvas: " + erro.getMessage());
        }
    }

    // Escreve o caderninho de capas no disco, para a gente não esquecer tudo ao fechar o programa.
    private void salvarCapas() throws IOException {
        pastaCapas.mkdirs();
        try (Writer escritor = new OutputStreamWriter(
                new FileOutputStream(arquivoPreferenciasCapas), StandardCharsets.UTF_8)) {
            capasPorMusica.store(escritor, "Capas do PlayIt");
        }
    }

    // Deixa uma capa padrão na pasta de capas; se você trocar esse arquivo, o PlayIt usa a sua.
    // (Um presentinho: a gente entrega uma capa pronta e deixa você customizar se quiser.)
    private void copiarCapaPadraoParaPasta() {
        File destino = new File(pastaCapas, "capa_padrao.png");
        // Já existe? Então não mexe. Pode ser a sua, e ninguém gosta de ter capa sobrescrita.
        if (destino.exists()) {
            return;
        }
        try {
            ImageIO.write(desenharCapaPadrao(800), "png", destino);
        } catch (IOException erro) {
            System.err.println("Não foi possível salvar a capa padrão: " + erro.getMessage());
        }
    }

    // Carrega a capa padrão do disco; se o arquivo sumiu ou está corrompido, desenha uma na hora.
    private ImageIcon carregarCapaPadrao() {
        BufferedImage imagem = lerImagem(new File(pastaCapas, "capa_padrao.png"));
        if (imagem == null) {
            imagem = desenharCapaPadrao(800);
        }
        return new ImageIcon(imagem);
    }

    // Lê uma imagem do disco. Se falhar, devolve null em vez de gritar uma exceção.
    private BufferedImage lerImagem(File arquivo) {
        if (arquivo == null || !arquivo.isFile()) {
            return null;
        }
        try {
            return ImageIO.read(arquivo);
        } catch (IOException erro) {
            return null;
        }
    }

    // Capa desenhada pelo próprio programa: vinil sobre fundo grafite, com o nome do app.
    // Cada pixel aqui foi pintado à mão. (Bom, por um computador, mas com muito carinho.)
    private BufferedImage desenharCapaPadrao(int lado) {
        BufferedImage imagem = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = imagem.createGraphics();
        // Antialiasing ligado, senão o disco ficava com bordas serrilhadas, tipo desenho de 1995.
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Fundo: um degradê da esquerda-cima (escuro) à direita-baixo (mais claro).
        g2.setPaint(new GradientPaint(0, 0, new Color(33, 38, 50),
                lado, lado, new Color(64, 76, 100)));
        g2.fillRect(0, 0, lado, lado);

        // O disco de vinil: um círculo preto grandão, um pouco acima do centro
        // (o texto fica embaixo e precisa de espaço).
        double centroX = lado / 2.0;
        double centroY = lado * 0.40;
        double raio = lado * 0.33;

        g2.setColor(new Color(12, 14, 19));
        g2.fill(new Ellipse2D.Double(centroX - raio, centroY - raio, raio * 2, raio * 2));

        // Os sulcos do vinil: anéis finíssimos, alternando entre mais e menos visíveis,
        // pra dar aquele brilho de disco de verdade.
        g2.setStroke(new BasicStroke(Math.max(1f, lado / 320f)));
        int anel = 0;
        for (double r = raio * 0.40; r < raio * 0.97; r += raio * 0.055) {
            g2.setColor(new Color(255, 255, 255, anel % 2 == 0 ? 22 : 10));
            g2.draw(new Ellipse2D.Double(centroX - r, centroY - r, r * 2, r * 2));
            anel++;
        }

        // A etiqueta branca no meio e o furinho onde o pino da vitrola entraria.
        double rotulo = raio * 0.30;
        g2.setColor(new Color(236, 238, 243));
        g2.fill(new Ellipse2D.Double(centroX - rotulo, centroY - rotulo, rotulo * 2, rotulo * 2));
        double furo = raio * 0.07;
        g2.setColor(new Color(12, 14, 19));
        g2.fill(new Ellipse2D.Double(centroX - furo, centroY - furo, furo * 2, furo * 2));

        // Os textos: "PLAYIT" grandão e "CAPA PADRÃO" menor, avisando que essa capa é só quebra-galho.
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.round(lado * 0.10f)));
        desenharTextoCentralizado(g2, "PLAYIT", centroX, lado * 0.80);

        g2.setColor(new Color(169, 177, 190));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.round(lado * 0.036f)));
        desenharTextoCentralizado(g2, "CAPA PADRÃO", centroX, lado * 0.87);

        g2.dispose();
        return imagem;
    }

    // Escreve um texto centralizado num ponto. O Java não faz isso de graça: a gente mede
    // a largura do texto e recua metade dela. Matemática de escola, mas funciona.
    private void desenharTextoCentralizado(Graphics2D g2, String texto,
            double centroX, double linhaBase) {
        FontMetrics medidas = g2.getFontMetrics();
        float x = (float) (centroX - medidas.stringWidth(texto) / 2.0);
        g2.drawString(texto, x, (float) linhaBase);
    }

    // Mostra a capa salva para a faixa; se não houver, volta para a capa padrão.
    private void mostrarCapaDaMusica(File musica) {
        // Consulta o caderninho: "essa música tem capa própria?"
        BufferedImage capa = null;
        String nomeCapa = capasPorMusica.getProperty(musica.getName());
        if (nomeCapa != null) {
            capa = lerImagem(new File(pastaCapas, nomeCapa));
        }

        // Tem capa e o arquivo está lá? Usa. Senão, a capa padrão segura a barra.
        imagemCapaAtual = capa != null ? new ImageIcon(capa) : capaPadrao;
        ajustarCapaAoPainel();
    }

    // Escala a capa para caber no quadro, mantendo a proporção e arredondando os cantos.
    // (Capa esticada, tipo foto de documento, é crime visual.)
    private void ajustarCapaAoPainel() {
        // Se a janela ainda não está pronta, melhor esperar.
        if (capaMusica == null || imagemCapaAtual == null) {
            return;
        }

        // Pega o menor lado disponível (largura ou altura) e tira uma folguinha para a capa respirar.
        int disponivel = Math.min(capaMusica.getWidth(), capaMusica.getHeight()) - 8;
        if (disponivel < 60) {
            return;
        }

        Image original = imagemCapaAtual.getImage();
        int larguraOriginal = original.getWidth(null);
        int alturaOriginal = original.getHeight(null);
        if (larguraOriginal <= 0 || alturaOriginal <= 0) {
            return;
        }

        // Calcula o quanto precisa encolher (ou crescer) para caber, sem deformar nada.
        double escala = Math.min((double) disponivel / larguraOriginal,
                (double) disponivel / alturaOriginal);
        int novaLargura = Math.max(1, (int) Math.round(larguraOriginal * escala));
        int novaAltura = Math.max(1, (int) Math.round(alturaOriginal * escala));

        // Agora é só pendurar a imagem pronta na moldura (o JLabel).
        capaMusica.setText("");
        capaMusica.setIcon(new ImageIcon(
                redimensionarComCantosArredondados(original, novaLargura, novaAltura)));
    }

    // Encolhe a imagem com qualidade e arredonda os cantinhos.
    private BufferedImage redimensionarComCantosArredondados(Image origem, int largura, int altura) {
        BufferedImage atual = paraBufferedImage(origem);

        // Reduzir pela metade várias vezes preserva mais nitidez em imagens muito grandes.
        // Passar de 4000 pixels para 400 de uma vez dá um resultado borrado, tipo foto de celular antigo.
        while (atual.getWidth() / 2 >= largura && atual.getHeight() / 2 >= altura) {
            atual = desenharRedimensionada(atual,
                    atual.getWidth() / 2, atual.getHeight() / 2, false);
        }
        // O último passo leva ao tamanho final e é o único que arredonda os cantos.
        return desenharRedimensionada(atual, largura, altura, true);
    }

    // O pincel de verdade: desenha a imagem num tamanho novo, com a melhor qualidade que o Java oferece.
    private BufferedImage desenharRedimensionada(BufferedImage origem, int largura, int altura,
            boolean arredondar) {
        BufferedImage saida = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = saida.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        if (arredondar) {
            // O "clip" funciona como um molde de biscoito: só o que cabe dentro do molde aparece.
            int arco = Math.max(12, Math.min(largura, altura) / 14);
            g2.setClip(new RoundRectangle2D.Float(0, 0, largura, altura, arco, arco));
        }
        g2.drawImage(origem, 0, 0, largura, altura, null);
        g2.dispose();
        return saida;
    }

    // Transforma qualquer Image em BufferedImage, o formato que a gente sabe manipular.
    private BufferedImage paraBufferedImage(Image imagem) {
        // Se já é do tipo certo, não faz nada. Trabalho a menos é a melhor parte do trabalho.
        if (imagem instanceof BufferedImage buffered) {
            return buffered;
        }
        // Senão, copia para uma BufferedImage nova.
        BufferedImage copia = new BufferedImage(
                imagem.getWidth(null), imagem.getHeight(null), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = copia.createGraphics();
        g2.drawImage(imagem, 0, 0, null);
        g2.dispose();
        return copia;
    }

    // Copia a imagem escolhida para a pasta de capas e lembra qual faixa usa qual capa.
    private void escolherCapa() {
        // Sem faixa selecionada, não há música para dar capa. A gente avisa e desiste.
        File musica = listaMusicas.getSelectedValue();
        if (musica == null) {
            statusAtual.setText("SELECIONE UMA FAIXA PRIMEIRO");
            return;
        }

        // Abre o seletor já na pasta de capas, só aceitando formatos de imagem comuns.
        JFileChooser seletor = new JFileChooser(pastaCapas);
        seletor.setDialogTitle("Escolher capa para " + musica.getName());
        seletor.setFileSelectionMode(JFileChooser.FILES_ONLY);
        seletor.setFileFilter(new FileNameExtensionFilter(
                "Imagens (PNG, JPG, GIF e BMP)", "png", "jpg", "jpeg", "gif", "bmp"));

        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        // Tenta abrir a imagem. Se o arquivo for uma "imagem" que na verdade não é imagem, avisa.
        File escolhida = seletor.getSelectedFile();
        BufferedImage imagem = lerImagem(escolhida);
        if (imagem == null) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível abrir essa imagem.",
                    "Capa inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Salva sempre em PNG, com o nome da música + ".png", para cada música ter a sua.
            pastaCapas.mkdirs();
            String nomeCapa = musica.getName() + ".png";
            ImageIO.write(imagem, "png", new File(pastaCapas, nomeCapa));

            // Anota no caderninho "esta música usa esta capa" e grava no disco.
            capasPorMusica.setProperty(musica.getName(), nomeCapa);
            salvarCapas();

            // E mostra o resultado na hora. A parte mais satisfatória.
            mostrarCapaDaMusica(musica);
            statusAtual.setText("CAPA ATUALIZADA");
        } catch (IOException erro) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar a capa:\n" + erro.getMessage(),
                    "Erro ao salvar capa", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Ponto de entrada para abrir o PlayIt diretamente por esta classe.
    // O invokeLater garante que a janela nasça na thread certa do Swing.

    // =================================================================================
    // Classes auxiliares aninhadas (mantêm tudo dentro de JanelaPlayIt)
    // Os inquilinos do prédio: pequenos, especializados e muito bem comportados.
    // =================================================================================

    // Cartão com fundo arredondado e borda fina; as cores mudam junto com o tema.
    // É um JPanel que fez academia de design.
    static class PainelCartao extends JPanel {

        private static final long serialVersionUID = 1L;

        // Cores iniciais do tema escuro. O aplicarTema() troca quando for preciso.
        private Color corFundo = CARTAO_ESCURO;
        private Color corBorda = BORDA_ESCURO;

        PainelCartao(LayoutManager layout) {
            super(layout);
            // Transparente: quem pinta o fundo arredondado somos nós, não o Swing.
            setOpaque(false);
        }

        // Troca as cores e manda redesenhar. Sem o repaint, a mudança só aparece quando alguém lembra.
        void setCores(Color fundo, Color borda) {
            this.corFundo = fundo;
            this.corBorda = borda;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            // Primeiro o preenchimento, depois o contorno. Ordem inversa e a borda some.
            g2.setColor(corFundo);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24));
            g2.setColor(corBorda);
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Botão desenhado à mão: cantos arredondados, hover e estado pressionado em todos os temas.
    // O JButton padrão do Swing é feio; a gente pegou ele, deu um banho e uma roupa nova.
    static class BotaoPlayIt extends JButton {

        private static final long serialVersionUID = 1L;

        // O tipo do botão (principal, secundário ou discreto) e a paleta de cores dele.
        // Os valores iniciais são os do tema escuro, até alguém chamar o atualizarPaleta().
        private final int tipo;
        private Color corFundo = BOTAO_ESCURO;
        private Color corHover = BOTAO_HOVER_ESCURO;
        private Color corPressionada = BOTAO_PRESSIONADO_ESCURO;
        private Color corTexto = TEXTO_ESCURO;
        private Color corDestaque = DESTAQUE;
        private Color corDestaqueHover = DESTAQUE_HOVER;
        private Color corDestaquePressionado = DESTAQUE_PRESSIONADO;
        private Color corTextoDestaque = TEXTO_DESTAQUE;

        BotaoPlayIt(String texto, int tipo) {
            super(texto);
            this.tipo = tipo;

            // O texto é desenhado por esta UI para não ficar "gravado" quando o botão está desativado.
            // Sem isso, o Swing escreve o texto desativado com um efeito de relevo dos anos 90.
            setUI(new BasicButtonUI() {
                @Override
                protected void paintText(Graphics g, AbstractButton botao,
                        Rectangle areaTexto, String texto) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(botao.getFont());
                    FontMetrics medidas = g2.getFontMetrics();

                    // Botão desativado fica com o texto mais apagadinho, tipo "estou aqui, mas não conte comigo".
                    Color cor = botao.getForeground();
                    if (!botao.isEnabled()) {
                        cor = new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 110);
                    }
                    g2.setColor(cor);
                    g2.drawString(texto, areaTexto.x, areaTexto.y + medidas.getAscent());
                    g2.dispose();
                }
            });

            // Tira tudo o que o Swing coloca por padrão (fundo, borda, foco)
            // porque a gente vai desenhar tudo sozinho.
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(tipo == BOTAO_PRINCIPAL ? TEXTO_DESTAQUE : TEXTO_ESCURO);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setHorizontalTextPosition(SwingConstants.RIGHT);
            setIconTextGap(10);
            setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
            // Mãozinha no mouse: convida ao clique.
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        // Recebe a paleta do tema atual (chamado a cada troca de tema).
        void atualizarPaleta(Color fundo, Color hover, Color pressionada, Color texto,
                Color destaque, Color destaqueHover, Color destaquePressionado,
                Color textoDestaque) {
            this.corFundo = fundo;
            this.corHover = hover;
            this.corPressionada = pressionada;
            this.corTexto = texto;
            this.corDestaque = destaque;
            this.corDestaqueHover = destaqueHover;
            this.corDestaquePressionado = destaquePressionado;
            this.corTextoDestaque = textoDestaque;
            // O botão principal usa o texto de destaque (branco); os outros usam o texto normal do tema.
            setForeground(tipo == BOTAO_PRINCIPAL ? textoDestaque : texto);
            repaint();
        }

        // Aqui o botão se desenha: primeiro o fundo (que muda com o mouse), depois texto e ícone.
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            // Descobre o humor do botão: ativo? Com o mouse por cima? Sendo apertado?
            ButtonModel modelo = getModel();
            boolean ativo = isEnabled();
            boolean pressionado = ativo && modelo.isPressed() && modelo.isArmed();
            boolean sobre = ativo && modelo.isRollover();

            // Cada humor tem a sua cor. O principal é vermelhão, o discreto é transparente quando parado
            // e o secundário é cinza.
            Color base;
            if (tipo == BOTAO_PRINCIPAL) {
                base = pressionado ? corDestaquePressionado
                        : (sobre ? corDestaqueHover : corDestaque);
            } else if (tipo == BOTAO_DISCRETO) {
                base = pressionado ? corPressionada : (sobre ? corHover : null);
            } else {
                base = pressionado ? corPressionada : (sobre ? corHover : corFundo);
            }

            // Botão desativado fica semitransparente. Fantasminha amigável.
            if (!ativo) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            }

            // Desenha o retângulo arredondado de fundo (se houver cor) e,
            // nos discretos, um contorno fininho.
            RoundRectangle2D forma = new RoundRectangle2D.Float(
                    0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            if (base != null) {
                g2.setColor(base);
                g2.fill(forma);
            }
            if (tipo == BOTAO_DISCRETO) {
                g2.setColor(new Color(corTexto.getRed(), corTexto.getGreen(),
                        corTexto.getBlue(), 45));
                g2.draw(forma);
            }
            g2.dispose();

            // O fundo está pronto; agora o Swing cuida do texto e do ícone por cima.
            super.paintComponent(g);
        }
    }

    // Todos os ícones do PlayIt, desenhados como formas vetoriais.
    // A "lista de materiais" do nosso ateliê de ícones.
    enum TipoIcone {
        PLAY, PAUSAR, ANTERIOR, PROXIMA, ADICIONAR, CAPA, LIMPAR, SOL, LUA, MUSICA
    }

    // Ícone vetorial: tudo é desenhado numa grade de 24 x 24 e escalado para o tamanho pedido.
    // A cor vem do componente que o exibe, então o ícone acompanha o tema sozinho.
    // Um ícone só serve para qualquer tamanho e qualquer tema. Economia de verdade.
    static class IconePlayIt implements Icon {

        private final TipoIcone tipo;
        private final int tamanho;

        IconePlayIt(TipoIcone tipo, int tamanho) {
            this.tipo = tipo;
            this.tamanho = tamanho;
        }

        // O Swing pergunta o tamanho do ícone: quadrado, sempre. Nada de ícone retangular.
        @Override
        public int getIconWidth() {
            return tamanho;
        }

        @Override
        public int getIconHeight() {
            return tamanho;
        }

        // O Swing chama isso quando precisa desenhar o ícone. Aqui começa a arte.
        @Override
        public void paintIcon(Component componente, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                    RenderingHints.VALUE_STROKE_PURE);

            // A cor do ícone é a cor do texto do componente que o contém.
            // Se não tiver ninguém para perguntar, branco. Se o componente estiver desativado, apagadinho.
            Color cor = componente != null && componente.getForeground() != null
                    ? componente.getForeground() : Color.WHITE;
            if (componente != null && !componente.isEnabled()) {
                cor = new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 110);
            }
            g2.setColor(cor);

            // Posiciona e escala o desenho: a gente pinta sempre na grade de 24x24,
            // e o Java faz o zoom até o tamanho pedido.
            g2.translate(x, y);
            g2.scale(tamanho / 24.0, tamanho / 24.0);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Cada ícone tem o seu cantinho. Um switch gigante, mas bem-comportado.
            switch (tipo) {
                case PLAY:
                    desenharPlay(g2);
                    break;
                case PAUSAR:
                    // Pausar: duas barrinhas verticais, as duas com o mesmo tamanho (por isonomia).
                    g2.fill(new RoundRectangle2D.Double(6, 4.5, 4.4, 15, 2, 2));
                    g2.fill(new RoundRectangle2D.Double(13.6, 4.5, 4.4, 15, 2, 2));
                    break;
                case ANTERIOR:
                    // Anterior: uma barrinha na esquerda e um triângulo apontando pra trás.
                    g2.fill(new RoundRectangle2D.Double(4.5, 5, 2.6, 14, 1.2, 1.2));
                    desenharTriangulo(g2, 19.5, 5.2, 8.5, 12, 19.5, 18.8);
                    break;
                case PROXIMA:
                    // Próxima: o espelho do anterior (barrinha na direita, triângulo pra frente).
                    g2.fill(new RoundRectangle2D.Double(16.9, 5, 2.6, 14, 1.2, 1.2));
                    desenharTriangulo(g2, 4.5, 5.2, 15.5, 12, 4.5, 18.8);
                    break;
                case ADICIONAR:
                    // O bom e velho sinal de "mais": duas linhas que se cruzam no meio.
                    g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND));
                    g2.draw(new Line2D.Double(12, 5, 12, 19));
                    g2.draw(new Line2D.Double(5, 12, 19, 12));
                    break;
                case CAPA:
                    desenharCapa(g2);
                    break;
                case LIMPAR:
                    // Um "X" de manual: duas linhas em diagonal.
                    g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND));
                    g2.draw(new Line2D.Double(6.5, 6.5, 17.5, 17.5));
                    g2.draw(new Line2D.Double(17.5, 6.5, 6.5, 17.5));
                    break;
                case SOL:
                    desenharSol(g2);
                    break;
                case LUA:
                    desenharLua(g2);
                    break;
                case MUSICA:
                    desenharNotaMusical(g2);
                    break;
                default:
                    break;
            }

            g2.dispose();
        }

        // O triângulo do Play, o ícone mais reconhecido do planeta depois do Wi-Fi.
        private void desenharPlay(Graphics2D g2) {
            desenharTriangulo(g2, 7.5, 4.8, 19.5, 12, 7.5, 19.2);
        }

        // Triângulo preenchido com pontas levemente arredondadas.
        // Preenche e contorna com a mesma cor: é o truque pra arredondar as pontas.
        private void desenharTriangulo(Graphics2D g2, double x1, double y1,
                double x2, double y2, double x3, double y3) {
            Path2D.Double triangulo = new Path2D.Double();
            triangulo.moveTo(x1, y1);
            triangulo.lineTo(x2, y2);
            triangulo.lineTo(x3, y3);
            triangulo.closePath();
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.fill(triangulo);
            g2.draw(triangulo);
        }

        // O ícone da capa: uma moldura, um solzinho e duas montanhas. O clássico "foto genérica".
        private void desenharCapa(Graphics2D g2) {
            g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new RoundRectangle2D.Double(3.5, 4.5, 17, 15, 4, 4));
            g2.fill(new Ellipse2D.Double(7.2, 8.2, 3.2, 3.2));

            // A cordilheira: uma linha quebrada, de leve, subindo e descendo.
            Path2D.Double montanha = new Path2D.Double();
            montanha.moveTo(4.8, 17.2);
            montanha.lineTo(9.5, 13.2);
            montanha.lineTo(13, 16.2);
            montanha.lineTo(15.5, 14.2);
            montanha.lineTo(19.2, 17.2);
            g2.draw(montanha);
        }

        // O sol: uma bolinha no meio e oito raios em volta, cada um a 45 graus do vizinho.
        private void desenharSol(Graphics2D g2) {
            g2.fill(new Ellipse2D.Double(7.8, 7.8, 8.4, 8.4));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                // Um pouquinho de trigonometria, aquela que a gente jurava que nunca ia usar na vida.
                double angulo = Math.PI / 4 * i;
                double cosseno = Math.cos(angulo);
                double seno = Math.sin(angulo);
                g2.draw(new Line2D.Double(
                        12 + cosseno * 7.4, 12 + seno * 7.4,
                        12 + cosseno * 10, 12 + seno * 10));
            }
        }

        // A lua: um círculo grande com uma mordida de outro círculo. Lua crescente, nível "mordida de bolacha".
        private void desenharLua(Graphics2D g2) {
            Area lua = new Area(new Ellipse2D.Double(4, 4, 16, 16));
            lua.subtract(new Area(new Ellipse2D.Double(9, 1.5, 15, 15)));
            g2.fill(lua);
        }

        // Duas colcheias ligadas por uma barra (nota musical dupla).
        // Cada haste nasce na borda direita da sua cabeça, e a barra liga o topo das duas hastes.
        // As cabeças usam o mesmo centro vertical e a mesma inclinação, então a segunda bolinha
        // fica exatamente alinhada com a primeira e com a sua haste.
        // (Antes ela vivia fugindo pro lugar errado. Agora está de coleira, no ponto certo.)
        private void desenharNotaMusical(Graphics2D g2) {
            // As medidas do desenho, todas na grade de 24x24. Mexa com carinho:
            // são elas que mantêm a nota em pé.
            double[] centrosX = {7.0, 17.0};
            double centroY = 17.8;
            double raioX = 3.4;
            double raioY = 2.6;
            double angulo = Math.toRadians(-20);
            double larguraHaste = 1.8;
            double topoBarra = 3.5;
            double alturaBarra = 3.0;

            // Guardam onde começa a primeira haste e onde termina a última, para a barra saber
            // até onde se esticar.
            double primeiraHaste = 0;
            double ultimaHaste = 0;

            for (int i = 0; i < centrosX.length; i++) {
                double centroX = centrosX[i];

                // Cabeça da nota: elipse levemente inclinada.
                // (Nota musical que se preze nunca fica retinha. Tem sempre um charme torto.)
                AffineTransform inclinacao = AffineTransform.getRotateInstance(
                        angulo, centroX, centroY);
                Ellipse2D.Double cabeca = new Ellipse2D.Double(
                        centroX - raioX, centroY - raioY, raioX * 2, raioY * 2);
                g2.fill(inclinacao.createTransformedShape(cabeca));

                // Ponto mais à direita da elipse inclinada: é onde a haste se encosta.
                // Fórmula da extensão horizontal de uma elipse rotacionada.
                double bordaDireita = centroX + Math.sqrt(
                        Math.pow(raioX * Math.cos(angulo), 2)
                        + Math.pow(raioY * Math.sin(angulo), 2));
                double xHaste = bordaDireita - larguraHaste;

                // A haste: um retângulo fino subindo da cabeça até a altura da barra.
                g2.fill(new Rectangle2D.Double(
                        xHaste, topoBarra, larguraHaste, centroY - topoBarra));

                // Anota as posições da primeira e da última haste.
                if (i == 0) {
                    primeiraHaste = xHaste;
                }
                ultimaHaste = xHaste + larguraHaste;
            }

            // Barra que une as duas hastes no topo. É ela que transforma duas notas soltas numa só.
            g2.fill(new Rectangle2D.Double(
                    primeiraHaste, topoBarra, ultimaHaste - primeiraHaste, alturaBarra));
        }
    }
}