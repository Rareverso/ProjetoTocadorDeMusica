package com.mycompany.projetotocadordemusica;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicoBancoMusica {

    @Autowired
    private ArquivoMusicaRepository repo;

    public boolean salvarNoBanco(File arquivo) {
        if (!Musica.ehArquivoWav(arquivo)) {
            System.out.println("Arquivo ignorado: o banco do PlayIt aceita somente WAV.");
            return false;
        }

        try {
            String nome = arquivo.getName();
            byte[] bytes = Files.readAllBytes(arquivo.toPath());

            ArquivoMusica novaMusica = new ArquivoMusica(nome, bytes);
            repo.save(novaMusica);

            System.out.println("Musica WAV salva no H2: " + nome);
            return true;
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo WAV: " + e.getMessage());
            return false;
        }
    }

    /** Retorna somente WAVs, mesmo se houver registros antigos de outros formatos no banco. */
    public List<ArquivoMusica> listarTodas() {
        return repo.findAll().stream()
                .filter(musica -> musica != null
                        && Musica.temExtensaoWav(musica.getNome()))
                .collect(Collectors.toList());
    }

    public File extrairParaPasta(ArquivoMusica musicaBanco, Path pastaDestino) throws IOException {
        if (musicaBanco == null
                || !Musica.temExtensaoWav(musicaBanco.getNome())) {
            throw new IOException("Somente arquivos WAV podem ser extraidos.");
        }
        if (pastaDestino == null || !Files.isDirectory(pastaDestino)) {
            throw new IOException("A pasta de destino nao existe.");
        }

        Path nomeArquivo = Path.of(musicaBanco.getNome()).getFileName();
        if (nomeArquivo == null || !nomeArquivo.toString().equals(musicaBanco.getNome())) {
            throw new IOException("Nome de arquivo invalido no banco de dados.");
        }

        Path pastaAbsoluta = pastaDestino.toAbsolutePath().normalize();
        Path caminhoFinal = pastaAbsoluta.resolve(nomeArquivo).normalize();
        if (!caminhoFinal.startsWith(pastaAbsoluta)) {
            throw new IOException("Caminho de destino invalido.");
        }

        if (!Files.exists(caminhoFinal)) {
            Files.write(caminhoFinal, musicaBanco.getDados());
        }

        return caminhoFinal.toFile();
    }
}
