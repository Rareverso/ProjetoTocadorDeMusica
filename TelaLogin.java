package com.mycompany.projetotocadordemusica;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.Image;
import java.net.URL;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.AbstractDocument;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class TelaLogin extends JFrame {

    private static final long serialVersionUID = 1L;

    private final LogIn loginServico;
    private final Cadastro cadastroServico;

    private final JTextField campoUsuario = new JTextField(24);
    private final JPasswordField campoSenha = new JPasswordField(24);

    private boolean acessoAutorizado;
    private final CountDownLatch travaJanela = new CountDownLatch(1);

    public TelaLogin(
            Frame proprietario,
            LogIn loginServico,
            Cadastro cadastroServico) {

        super("Acesso ao PlayIt");
        aplicarIconeLogin();
        this.loginServico = loginServico;
        this.cadastroServico = cadastroServico;

        configurarCampoUsuario();
        montarInterface();
    }

    private void aplicarIconeLogin() {
        URL url = getClass().getResource("/imagens/LoginIcon.png");
        if (url != null) {
            Image imagem = new ImageIcon(url).getImage();
            setIconImage(imagem);
        }
    }

    /** Aplica a mesma regra durante digitacao, colagem e substituicao de texto. */
    private void configurarCampoUsuario() {
        campoUsuario.setToolTipText(
                "Ate 100 caracteres: letras, numeros e espacos. Sem simbolos, emojis ou palavroes.");

        ((AbstractDocument) campoUsuario.getDocument()).setDocumentFilter(
                new DocumentFilter() {
                    @Override
                    public void insertString(
                            FilterBypass fb,
                            int offset,
                            String texto,
                            javax.swing.text.AttributeSet atributos)
                            throws BadLocationException {
                        replace(fb, offset, 0, texto, atributos);
                    }

                    @Override
                    public void replace(
                            FilterBypass fb,
                            int offset,
                            int tamanho,
                            String texto,
                            javax.swing.text.AttributeSet atributos)
                            throws BadLocationException {

                        String atual = fb.getDocument().getText(
                                0, fb.getDocument().getLength());
                        String inserido = texto == null ? "" : texto;
                        String proposto = atual.substring(0, offset)
                                + inserido
                                + atual.substring(offset + tamanho);

                        if (ValidadorPerfil.permiteEdicao(proposto)) {
                            fb.replace(offset, tamanho, inserido, atributos);
                        } else {
                            Toolkit.getDefaultToolkit().beep();
                        }
                    }
                });
    }

    private void montarInterface() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new java.awt.Dimension(420, 260));
        java.awt.Rectangle area;
        try {
            area = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        } catch (java.awt.HeadlessException erro) {
            area = new java.awt.Rectangle(0, 0, 1280, 800);
        }
        setSize(Math.min(540, area.width - 30), Math.min(320, area.height - 30));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                travaJanela.countDown();
            }
        });

        JPanel principal = new JPanel(new BorderLayout(12, 12));
        principal.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel titulo = new JLabel("Bem-vindo ao PlayIt");
        titulo.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 21));

        JPanel campos = new JPanel(new GridLayout(2, 2, 8, 10));
        JLabel rotuloUsuario = new JLabel("Usuário:");
        JLabel rotuloSenha = new JLabel("Senha:");
        java.awt.Font fonteCampos = new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 14);
        rotuloUsuario.setFont(fonteCampos);
        rotuloSenha.setFont(fonteCampos);
        campoUsuario.setFont(fonteCampos);
        campoSenha.setFont(fonteCampos);
        campos.add(rotuloUsuario);
        campos.add(campoUsuario);
        campos.add(rotuloSenha);
        campos.add(campoSenha);

        JButton botaoEntrar = new JButton("Entrar");
        JButton botaoCadastrar = new JButton("Criar conta");

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        botoes.add(botaoEntrar);
        botoes.add(botaoCadastrar);

        botaoEntrar.addActionListener(e -> realizarLogin());
        botaoCadastrar.addActionListener(e -> realizarCadastro());
        campoSenha.addActionListener(e -> realizarLogin());

        getRootPane().setDefaultButton(botaoEntrar);

        principal.add(titulo, BorderLayout.NORTH);
        principal.add(campos, BorderLayout.CENTER);
        principal.add(botoes, BorderLayout.SOUTH);
        setContentPane(principal);
    }

    public boolean solicitarAcesso() {
        acessoAutorizado = false;

        SwingUtilities.invokeLater(() -> {
            setVisible(true);
            toFront();
            requestFocus();
        });

        try {
            travaJanela.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return acessoAutorizado;
    }

    private boolean validarCampos() {
        String usuario = ValidadorPerfil.normalizar(campoUsuario.getText());
        if (!ValidadorPerfil.ehValido(usuario)) {
            JOptionPane.showMessageDialog(
                    this,
                    ValidadorPerfil.mensagemRegra(),
                    "Nome de usuario invalido",
                    JOptionPane.WARNING_MESSAGE
            );
            campoUsuario.requestFocusInWindow();
            return false;
        }

        if (campoSenha.getPassword().length == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Preencha a senha.",
                    "Atencao",
                    JOptionPane.WARNING_MESSAGE
            );
            campoSenha.requestFocusInWindow();
            return false;
        }

        return true;
    }

    private void realizarLogin() {
        if (!validarCampos()) {
            return;
        }

        String usuario = ValidadorPerfil.normalizar(campoUsuario.getText());
        String senha = new String(campoSenha.getPassword());

        try {
            boolean autenticado = loginServico.executar(usuario, senha);

            if (autenticado) {
                acessoAutorizado = true;
                travaJanela.countDown();
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Usuario ou senha incorretos.",
                        "Falha no acesso",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nao foi possivel verificar o acesso ao banco de dados.\n"
                    + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void realizarCadastro() {
        if (!validarCampos()) {
            return;
        }

        String usuario = ValidadorPerfil.normalizar(campoUsuario.getText());
        String senha = new String(campoSenha.getPassword());

        try {
            Usuario novoUsuario = new Usuario(usuario, senha);
            boolean cadastrado = cadastroServico.executar(novoUsuario);

            if (cadastrado) {
                JOptionPane.showMessageDialog(
                        this,
                        "Conta criada com sucesso! Agora faca seu login."
                );
                campoSenha.setText("");
                campoUsuario.requestFocusInWindow();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Esse usuario ja esta cadastrado ou os dados sao invalidos.",
                        "Cadastro nao realizado",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nao foi possivel realizar o cadastro.\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
