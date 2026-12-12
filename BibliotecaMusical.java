package com.mycompany.projetotocadordemusica;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BibliotecaMusical {

    private final List<Musica> musicas;

    public BibliotecaMusical() {
        musicas = new ArrayList<>();
    }

    public List<Musica> carregarPasta(String pasta) {
        musicas.clear();

        if (pasta == null || pasta.isBlank()) {
            System.out.println("Erro: pasta nao informada.");
            return getMusicas();
        }

        File diretorio = new File(pasta);
        if (!diretorio.isDirectory()) {
            System.out.println("Erro: pasta nao encontrada.");
            return getMusicas();
        }

        procurarMusicas(diretorio);
        musicas.sort(Comparator.comparing(Musica::getNome, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Musica::getCaminho, String.CASE_INSENSITIVE_ORDER));
        return getMusicas();
    }

    private void procurarMusicas(File pasta) {
        File[] arquivos = pasta.listFiles();
        if (arquivos == null) {
            return;
        }

        for (File arquivo : arquivos) {
            if (Files.isSymbolicLink(arquivo.toPath())) {
                continue;
            }
            if (arquivo.isDirectory()) {
                procurarMusicas(arquivo);
            } else if (Musica.ehArquivoWav(arquivo)) {
                musicas.add(new Musica(
                        arquivo.getName(),
                        arquivo.getAbsolutePath(),
                        "wav"));
            }
        }
    }

    public void listarMusicas() {
        if (musicas.isEmpty()) {
            System.out.println("Nenhum arquivo WAV encontrado.");
            return;
        }

        for (Musica musica : musicas) {
            System.out.println("Nome: " + musica.getNome());
            System.out.println("Caminho: " + musica.getCaminho());
            System.out.println("Formato: WAV");
            System.out.println("------------------------------");
        }
    }

    public int quantidadeMusicas() {
        return musicas.size();
    }

    public List<Musica> getMusicas() {
        return new ArrayList<>(musicas);
    }

    public void reproduzirMusica(Musica musica) {
        if (musica == null) {
            return;
        }

        File arquivo = musica.getArquivoAudio();
        if (!Musica.ehArquivoWav(arquivo)) {
            System.out.println("Somente arquivos WAV podem ser reproduzidos.");
            return;
        }

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(arquivo);
            } else {
                System.out.println("Erro: sistema nao suporta a abertura automatica de arquivos.");
            }
        } catch (IOException e) {
            System.out.println("Erro ao tentar tocar a musica: " + e.getMessage());
        }
    }

    public List<Musica> buscarPorNome(String termoBusca) {
        List<Musica> resultados = new ArrayList<>();
        if (termoBusca == null) {
            return resultados;
        }

        String termo = termoBusca.toLowerCase(java.util.Locale.ROOT);
        for (Musica musica : musicas) {
            if (musica.getNome().toLowerCase(java.util.Locale.ROOT).contains(termo)) {
                resultados.add(musica);
            }
        }
        return resultados;
    }
}
