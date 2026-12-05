package com.mycompany.projetotocadordemusica;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Tela de Login Principal do PlayIt - Studio Edition.
 * Sem sobreposição de componentes, sem caracteres quebrados e com persistência garantida em disco.
 */
public class TelaLogin extends JFrame {

    private static final long serialVersionUID = 1L;
    private JTextField campoUsuario;
    private JPasswordField campoSenha;
    private JButton botaoEntrar;
    private JButton botaoCriarConta;
    private JLabel labelStatus;

    // Salva dentro da mesma pasta MusicasPlayt usada pelo GerenciadorPastas
    private static final File PASTA_DADOS = new File(System.getProperty("user.home"), "MusicasPlayt");
    private static final File ARQUIVO_CONTAS = new File(PASTA_DADOS, "contas_playit.properties");

    // Cores do tema
    private static final Color FUNDO_TOPO = new Color(13, 15, 22);
    private static final Color FUNDO_BASE = new Color(24, 18, 42);
    private static final Color CARTAO = new Color(22, 25, 35);
    private static final Color BORDA_CARTAO = new Color(58, 52, 86);
    private static final Color CAMPO_FUNDO = new Color(14, 16, 23);
    private static final Color ROXO_PRINCIPAL = new Color(124, 58, 237);
    private static final Color ROXO_HOVER = new Color(139, 92, 246);
    private static final Color TEXTO_CLARO = new Color(246, 247, 250);
    private static final Color TEXTO_SECUNDARIO = new Color(160, 169, 184);

    public TelaLogin() {
        setTitle("PlayIt - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);

        carregarIcone();
        criarInterface();
    }

    private void carregarIcone() {
        String[] caminhos = {"/imagens/LoginIcon.png", "/imagens/PlayIt.png", "/PlayIt.png"};
        for (String caminho : caminhos) {
            URL url = getClass().getResource(caminho);
            if (url != null) {
                setIconImage(new ImageIcon(url).getImage());
                return;
            }
        }
    }

    private void criarInterface() {
        JPanel painelFundo = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, FUNDO_TOPO, getWidth(), getHeight(), FUNDO_BASE));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDA_CARTAO);
                g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
            }
        };
        painelFundo.setBorder(BorderFactory.createEmptyBorder(20, 36, 32, 36));

        // --- BARRA SUPERIOR (BOTÃO FECHAR LIMPO) ---
        JPanel barraTopo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barraTopo.setOpaque(false);

        JButton botaoFechar = new JButton("X");
        botaoFechar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        botaoFechar.setForeground(TEXTO_SECUNDARIO);
        botaoFechar.setBackground(FUNDO_TOPO);
        botaoFechar.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        botaoFechar.setFocusPainted(false);
        botaoFechar.setContentAreaFilled(false);
        botaoFechar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botaoFechar.addActionListener(e -> System.exit(0));
        botaoFechar.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { botaoFechar.setForeground(Color.WHITE); }
            @Override public void mouseExited(MouseEvent e) { botaoFechar.setForeground(TEXTO_SECUNDARIO); }
        });
        barraTopo.add(botaoFechar);
        painelFundo.add(barraTopo, BorderLayout.NORTH);

        // --- CENTRO: CABEÇALHO + CARTÃO ---
        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);

        JLabel lblLogo = new JLabel("PLAYIT");
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 38));
        lblLogo.setForeground(TEXTO_CLARO);

        JLabel lblSub = new JLabel("STUDIO AUDIO PLAYER");
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSub.setForeground(new Color(167, 139, 250));

        centro.add(Box.createVerticalStrut(8));
        centro.add(lblLogo);
        centro.add(Box.createVerticalStrut(4));
        centro.add(lblSub);
        centro.add(Box.createVerticalStrut(28));

        // --- CARTÃO DO FORMULÁRIO (SEM TRANSPARÊNCIA BUGADA) ---
        JPanel painelForm = new JPanel() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARTAO);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 22, 22));
                g2.setColor(BORDA_CARTAO);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 22, 22));
                g2.dispose();
            }
        };
        painelForm.setOpaque(false);
        painelForm.setLayout(new BoxLayout(painelForm, BoxLayout.Y_AXIS));
        painelForm.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        painelForm.setMaximumSize(new Dimension(410, 420));

        JLabel lblUser = criarRotuloCampo("NOME DE USUÁRIO");
        campoUsuario = new JTextField();
        estilizarCampo(campoUsuario);

        JLabel lblPass = criarRotuloCampo("SENHA DE ACESSO");
        campoSenha = new JPasswordField();
        estilizarCampo(campoSenha);

        labelStatus = new JLabel(" ");
        labelStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelStatus.setForeground(new Color(248, 113, 113));
        labelStatus.setPreferredSize(new Dimension(350, 22));
        labelStatus.setMaximumSize(new Dimension(350, 22));
        labelStatus.setHorizontalAlignment(SwingConstants.CENTER);

        botaoEntrar = criarBotaoEstilizado("ACESSAR ESTÚDIO", ROXO_PRINCIPAL, ROXO_HOVER, Color.WHITE);
        botaoCriarConta = criarBotaoEstilizado("Criar Nova Conta / Salvar", new Color(36, 40, 56), new Color(50, 56, 76), TEXTO_CLARO);

        painelForm.add(lblUser);
        painelForm.add(Box.createVerticalStrut(6));
        painelForm.add(campoUsuario);
        painelForm.add(Box.createVerticalStrut(18));
        painelForm.add(lblPass);
        painelForm.add(Box.createVerticalStrut(6));
        painelForm.add(campoSenha);
        painelForm.add(Box.createVerticalStrut(14));
        painelForm.add(labelStatus);
        painelForm.add(Box.createVerticalStrut(14));
        painelForm.add(botaoEntrar);
        painelForm.add(Box.createVerticalStrut(10));
        painelForm.add(botaoCriarConta);

        centro.add(painelForm);
        painelFundo.add(centro, BorderLayout.CENTER);
        add(painelFundo);

        // Eventos
        botaoEntrar.addActionListener(e -> realizarLogin());
        botaoCriarConta.addActionListener(e -> criarOuSalvarConta());
        campoSenha.addActionListener(e -> realizarLogin());
    }

    private JLabel criarRotuloCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(TEXTO_SECUNDARIO);
        lbl.setMaximumSize(new Dimension(350, 18));
        return lbl;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setAlignmentX(Component.CENTER_ALIGNMENT);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setPreferredSize(new Dimension(350, 42));
        campo.setMaximumSize(new Dimension(350, 42));
        campo.setBackground(CAMPO_FUNDO);
        campo.setForeground(TEXTO_CLARO);
        campo.setCaretColor(TEXTO_CLARO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA_CARTAO, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
    }

    private JButton criarBotaoEstilizado(String texto, Color corNormal, Color corHover, Color corTexto) {
        JButton botao = new JButton(texto) {
            private static final long serialVersionUID = 1L;
            private boolean hover = false;
            {
                setAlignmentX(Component.CENTER_ALIGNMENT);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setForeground(corTexto);
                setPreferredSize(new Dimension(350, 44));
                setMaximumSize(new Dimension(350, 44));
                setFocusPainted(false);
                setBorderPainted(false);
                setContentAreaFilled(false);
                setOpaque(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? corHover : corNormal);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        return botao;
    }

    private void realizarLogin() {
        String usuario = campoUsuario.getText().trim();
        String senha = new String(campoSenha.getPassword()).trim();

        if (usuario.isEmpty() || senha.isEmpty()) {
            mostrarAviso("Preencha usuário e senha!", true);
            return;
        }

        Properties props = carregarBancoContas();
        String senhaSalva = props.getProperty("user." + usuario);

        if (senhaSalva != null && senhaSalva.equals(senha)) {
            abrirJanelaPrincipal(usuario);
        } else if (senhaSalva == null) {
            mostrarAviso("Conta não encontrada. Clique em Criar Nova Conta.", true);
        } else {
            mostrarAviso("Senha incorreta!", true);
        }
    }

    private void criarOuSalvarConta() {
        String usuario = campoUsuario.getText().trim();
        String senha = new String(campoSenha.getPassword()).trim();

        if (usuario.isEmpty() || senha.isEmpty()) {
            mostrarAviso("Digite usuário e senha para cadastrar!", true);
            return;
        }

        Properties props = carregarBancoContas();
        if (props.containsKey("user." + usuario)) {
            mostrarAviso("Usuário já cadastrado! Clique em Acessar Estúdio.", true);
            return;
        }

        props.setProperty("user." + usuario, senha);
        boolean salvou = salvarBancoContas(props);

        if (salvou) {
            mostrarAviso("Conta salva com sucesso! Entrando...", false);
            abrirJanelaPrincipal(usuario);
        } else {
            mostrarAviso("Erro ao gravar arquivo de conta no disco.", true);
        }
    }

    private void mostrarAviso(String mensagem, boolean erro) {
        labelStatus.setForeground(erro ? new Color(248, 113, 113) : new Color(52, 211, 153));
        labelStatus.setText(mensagem);
    }

    private Properties carregarBancoContas() {
        Properties props = new Properties();
        if (ARQUIVO_CONTAS.exists()) {
            try (InputStreamReader reader = new InputStreamReader(new FileInputStream(ARQUIVO_CONTAS), StandardCharsets.UTF_8)) {
                props.load(reader);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return props;
    }

    private boolean salvarBancoContas(Properties props) {
        try {
            if (!PASTA_DADOS.exists()) {
                PASTA_DADOS.mkdirs();
            }
            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(ARQUIVO_CONTAS), StandardCharsets.UTF_8)) {
                props.store(writer, "PlayIt - Contas Salvas");
                writer.flush();
            }
            return ARQUIVO_CONTAS.exists();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void abrirJanelaPrincipal(String usuario) {
        dispose();
        SwingUtilities.invokeLater(() -> new JanelaPlayIt(usuario).setVisible(true));
    }
}