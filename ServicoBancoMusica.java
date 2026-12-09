package com.exemplo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class ServicoBancoMusica {

    @Autowired
    private ArquivoMusicaRepository repo;

    public boolean salvarNoBanco(File arquivo) {
        try {
            String nome = arquivo.getName();
            byte[] bytes = Files.readAllBytes(arquivo.toPath());

            ArquivoMusica novaMusica = new ArquivoMusica(nome, bytes);
            repo.save(novaMusica);

            System.out.println("Música salva no H2: " + nome);
            return true;
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo: " + e.getMessage());
            return false;
        }
    }

    public List<ArquivoMusica> listarTodas() {
        return repo.findAll();
    }

    public File extrairParaPasta(ArquivoMusica musicaBanco, Path pastaDestino) throws IOException {
        Path caminhoFinal = pastaDestino.resolve(musicaBanco.getNome());
        
        if (!Files.exists(caminhoFinal)) {
            Files.write(caminhoFinal, musicaBanco.getDados());
        }
        
        return caminhoFinal.toFile();
    }
}
