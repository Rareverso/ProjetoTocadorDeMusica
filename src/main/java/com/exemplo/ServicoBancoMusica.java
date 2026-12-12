package com.exemplo;

import com.mycompany.projetotocadordemusica.BibliotecaLocal;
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
            if (repo.existsByNome(nome)) {
                return true;
            }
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

    public List<String> listarNomes() {
        return repo.listarNomes();
    }

    public File extrairParaPasta(ArquivoMusica musicaBanco, Path pastaDestino) throws IOException {
        return BibliotecaLocal.gravarFaixa(pastaDestino, musicaBanco.getNome(), musicaBanco.getDados()).toFile();
    }
}
