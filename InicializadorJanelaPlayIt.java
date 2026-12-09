package com.mycompany.projetotocadordemusica;

import com.exemplo.Cadastro;
import com.exemplo.LogIn;
import com.exemplo.TelaLogin;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import javax.swing.SwingUtilities;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.exemplo",
    "com.mycompany.projetotocadordemusica"
})
@EntityScan(basePackages = "com.exemplo")
@EnableJpaRepositories(basePackages = "com.exemplo")
public class InicializadorJanelaPlayIt {

    @Bean
    public CommandLineRunner iniciarInterface(
            ConfigurableApplicationContext contexto,
            LogIn login,
            Cadastro cadastro) {

        return args -> {
            TelaLogin telaLogin = new TelaLogin(
                    null,
                    login,
                    cadastro
            );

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
                    janela.toFront();
                });

                travaPrincipal.await();
            }

            System.exit(SpringApplication.exit(contexto, () -> 0));
        };
    }
}
