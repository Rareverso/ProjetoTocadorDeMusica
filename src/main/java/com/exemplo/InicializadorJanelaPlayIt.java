package com.exemplo;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import javax.swing.SwingUtilities;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.exemplo")
@EnableJpaRepositories(basePackages = "com.exemplo")
public class InicializadorJanelaPlayIt {

    @Bean
    public CommandLineRunner iniciarInterface(
            ConfigurableApplicationContext contexto,
            LogIn login,
            Cadastro cadastro,
            ServicoBancoMusica servicoBancoMusica) {

        return args -> {
            FutureTask<TelaLogin> criarTelaLogin = new FutureTask<>(
                    () -> new TelaLogin(null, login, cadastro));
            SwingUtilities.invokeAndWait(criarTelaLogin);
            TelaLogin telaLogin = criarTelaLogin.get();

            if (telaLogin.solicitarAcesso()) {
                CountDownLatch travaPrincipal = new CountDownLatch(1);

                SwingUtilities.invokeLater(() -> {
                    JanelaPlayIt janela = new JanelaPlayIt(servicoBancoMusica);
                    janela.addWindowListener(new WindowAdapter() {
                        @Override
                        public void windowClosed(WindowEvent e) {
                            travaPrincipal.countDown();
                        }
                    });
                    janela.setVisible(true);
                    janela.toFront();
                    janela.perguntarDownloadBiblioteca();
                });

                travaPrincipal.await();
            }

            System.exit(SpringApplication.exit(contexto, () -> 0));
        };
    }
}
