package com.mycompany.projetotocadordemusica;

import com.exemplo.Cadastro;
import com.exemplo.LogIn;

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

    public static void main(String[] args) {
        SpringApplication.run(InicializadorJanelaPlayIt.class, args);
    }

    @Bean
    public CommandLineRunner iniciarInterface(
            ConfigurableApplicationContext contexto,
            LogIn login,
            Cadastro cadastro) {

        return args -> SwingUtilities.invokeLater(() -> {

            TelaLogin telaLogin = new TelaLogin(
                    null,
                    login,
                    cadastro
            );

            if (telaLogin.solicitarAcesso()) {

                JanelaPlayIt janela = new JanelaPlayIt();
                janela.setVisible(true);

            } else {

                System.exit(
                    SpringApplication.exit(contexto, () -> 0)
                );
            }
        });
    }
}
