package com.exemplo;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.SwingUtilities;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Inicializa o contexto Spring do banco do Ramon e abre a janela PlayIt.
 */
@EnableAutoConfiguration
@EntityScan(basePackageClasses = ArquivoMusica.class)
@EnableJpaRepositories(basePackageClasses = ArquivoMusicaRepository.class)
@Import(ServicoBancoMusica.class)
public class MusicasPlayt {

    public static void main(String[] args) {
        prepararPastaDoBanco();

        ConfigurableApplicationContext contexto =
                new SpringApplicationBuilder(MusicasPlayt.class)
                        .headless(false)
                        .run(args);

        SwingUtilities.invokeLater(() -> abrirJanela(contexto));
    }

    /** Garante que a pasta usada pelo arquivo H2 exista antes da inicializacao. */
    private static void prepararPastaDoBanco() {
        try {
            Files.createDirectories(Path.of("banco-dados"));
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Nao foi possivel preparar a pasta do banco de dados.", e);
        }
    }

    /** Obtém o serviço gerenciado pelo Spring e o entrega à janela. */
    private static void abrirJanela(ConfigurableApplicationContext contexto) {
        try {
            ServicoBancoMusica servicoBanco =
                    contexto.getBean(ServicoBancoMusica.class);

            JanelaPlayIt janela = new JanelaPlayIt(servicoBanco);

            janela.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    contexto.close();
                }
            });

            janela.setVisible(true);
        } catch (RuntimeException e) {
            contexto.close();
            throw e;
        }
    }
}