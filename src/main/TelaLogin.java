
package com.mycompany.projetotocadordemusica;

import com.exemplo.Cadastro;
import com.exemplo.LogIn;
import com.exemplo.Usuario;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Frame;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class TelaLogin extends JDialog {

    private static final long serialVersionUID = 1L;

    private final LogIn loginServico;
    private final Cadastro cadastroServico;

    private final JTextField campoUsuario = new JTextField(20);
    private final JPasswordField campoSenha = new JPasswordField(20);

    private boolean acessoAutorizado = false;

    public TelaLogin(
            Frame proprietario,
            LogIn loginServico,
            Cadastro cadastroServico) {

        super(proprietario, "Acesso ao PlayIt", true);

        this.loginServico = loginServico;
        this.cadastroServico = cadastroServico;

        montarInterface();
    }

    private void montarInterface() {

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(390, 230);
        setLocationRelativeTo(getOwner());

        JPanel principal = new JPanel(new BorderLayout(12, 12));
        principal.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel titulo = new JLabel("Bem-vindo ao PlayIt");
        titulo.setFont(titulo.getFont().deriveFont(20f));

        JPanel campos = new JPanel(new GridLayout(2, 2, 8, 10));

        campos.add(new JLabel("Usuário:"));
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

        setVisible(true);

        return acessoAutorizado;
    }

    private boolean validarCampos() {

        if (campoUsuario.getText().trim().isEmpty()
                || campoSenha.getPassword().length == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Preencha usuário e senha.",
                    "Atenção",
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
                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Usuário ou senha incorretos.",
                        "Falha no acesso",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível verificar o acesso ao banco de dados.",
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
                        "Conta criada com sucesso! Agora faça seu login."
                );

                campoSenha.setText("");

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Esse usuário já está cadastrado.",
                        "Cadastro não realizado",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível realizar o cadastro.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
