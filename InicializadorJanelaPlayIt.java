package com.mycompany.projetotocadordemusica;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CountDownLatch;
import javax.swing.SwingUtilities;
import javax.swing.JFrame;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.mycompany.projetotocadordemusica")
@EntityScan(basePackages = "com.mycompany.projetotocadordemusica")
@EnableJpaRepositories(basePackages = "com.mycompany.projetotocadordemusica")
public class InicializadorJanelaPlayIt {

    /** Ponto de entrada Java: o nome precisa ser exatamente main, em minusculo. */
    public static void main(String[] args) {
        try {
            Path diretorioDados = Paths.get(
                    System.getProperty("user.home"), ".playit");
            Files.createDirectories(diretorioDados);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Nao foi possivel criar a pasta de dados do PlayIt.", e);
        }

        SpringApplication.run(InicializadorJanelaPlayIt.class, args);
    }

    /** Mantém compatibilidade com a chamada antiga InicializadorJanelaPlayIt.Main(args). */
    public static void Main(String[] args) {
        main(args);
    }

    @Bean
    public CommandLineRunner iniciarInterface(
            ConfigurableApplicationContext contexto,
            LogIn login,
            Cadastro cadastro,
            ServicoBancoMusica servicoBancoMusica) {

        return args -> {
            // Cria a tela de login na Event Dispatch Thread do Swing.
            final TelaLogin[] referenciaTela = new TelaLogin[1];
            SwingUtilities.invokeAndWait(() -> referenciaTela[0] =
                    new TelaLogin(null, login, cadastro));

            // Este metodo aguarda fora da EDT; assim os botoes continuam respondendo.
            TelaLogin telaLogin = referenciaTela[0];
            if (telaLogin.solicitarAcesso()) {
                CountDownLatch travaPrincipal = new CountDownLatch(1);

                SwingUtilities.invokeLater(() -> {
                    JanelaPlayIt janela = new JanelaPlayIt();
                    janela.addWindowListener(new WindowAdapter() {
                        @Override
                        public void windowClosed(WindowEvent e) {
                            travaPrincipal.countDown();
                        }
                    });
                    janela.setVisible(true);
                    janela.setExtendedState(JFrame.MAXIMIZED_BOTH);
                    janela.toFront();
                });

                travaPrincipal.await();
            }

            System.exit(SpringApplication.exit(contexto, () -> 0));
        };
    }
}
