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

            if (repo.existsByNome(nome)) {
                System.out.println("Musica WAV ja existe no banco (ignorada): " + nome);
                return true;
            }

            byte[] bytes = Files.readAllBytes(arquivo.toPath());

            ArquivoMusica novaMusica = new ArquivoMusica(nome, bytes);
            repo.save(novaMusica);

            System.out.println("Musica WAV salva no banco: " + nome);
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

    public List<String> listarNomes() {
        return repo.listarNomes();
    }

    public File extrairParaPasta(ArquivoMusica musicaBanco, Path pastaDestino) throws IOException {
        if (musicaBanco == null
                || !Musica.temExtensaoWav(musicaBanco.getNome())) {
            throw new IOException("Somente arquivos WAV podem ser extraidos.");
        }
        if (pastaDestino == null || !Files.isDirectory(pastaDestino)) {
            throw new IOException("A pasta de destino nao existe.");
        }

        return BibliotecaLocal.gravarFaixa(pastaDestino, musicaBanco.getNome(), musicaBanco.getDados()).toFile();
    }
}
