package com.mycompany.projetotocadordemusica;

import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import javax.swing.SwingUtilities;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.mycompany.projetotocadordemusica"
})
@EntityScan(basePackages = "com.mycompany.projetotocadordemusica")
@EnableJpaRepositories(basePackages = "com.mycompany.projetotocadordemusica")
public class InicializadorJanelaPlayIt {

    public static void main(String[] args) {
        FlatDarkLaf.setup();
        new SpringApplicationBuilder(InicializadorJanelaPlayIt.class)
                .headless(false)
                .run(args);
    }

    @Bean
    public CommandLineRunner iniciarInterface(
            ConfigurableApplicationContext contexto,
            LogIn login,
            Cadastro cadastro,
            ServicoBancoMusica servicoBancoMusica) {

        return args -> {
            TelaLogin telaLogin = new TelaLogin(
                    null,
                    login,
                    cadastro
            );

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
                });

                travaPrincipal.await();
            }

            System.exit(SpringApplication.exit(contexto, () -> 0));
        };
    }
}
