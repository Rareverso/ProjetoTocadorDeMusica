package com.exemplo;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class TelaLogin extends JFrame {

    private static final long serialVersionUID = 1L;

    private final LogIn loginServico;
    private final Cadastro cadastroServico;

    private final JTextField campoUsuario = new JTextField(20);
    private final JPasswordField campoSenha = new JPasswordField(20);

    private boolean acessoAutorizado;
    private final CountDownLatch travaJanela = new CountDownLatch(1);

    public TelaLogin(
            Frame proprietario,
            LogIn loginServico,
            Cadastro cadastroServico) {

        super("Acesso ao PlayIt");
        this.loginServico = loginServico;
        this.cadastroServico = cadastroServico;

        montarInterface();
    }

    private void montarInterface() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(390, 230);
        setLocationRelativeTo(null);
        setAlwaysOnTop(true);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                travaJanela.countDown();
            }
        });

        JPanel principal = new JPanel(new BorderLayout(12, 12));
        principal.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel titulo = new JLabel("Bem-vindo ao PlayIt");
        titulo.setFont(titulo.getFont().deriveFont(20f));

        JPanel campos = new JPanel(new GridLayout(2, 2, 8, 10));
        campos.add(new JLabel("Usuario:"));
        campos.add(campoUsuario);
        campos.add(new JLabel("Senha:"));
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
        if (campoUsuario.getText().trim().isEmpty()
                || campoSenha.getPassword().length == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Preencha usuario e senha.",
                    "Atencao",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        return true;
    }

    private void realizarLogin() {
        if (!validarCampos()) {
            return;
        }

        String usuario = campoUsuario.getText().trim();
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

        String usuario = campoUsuario.getText().trim();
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
                        "Esse usuario ja esta cadastrado.",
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
