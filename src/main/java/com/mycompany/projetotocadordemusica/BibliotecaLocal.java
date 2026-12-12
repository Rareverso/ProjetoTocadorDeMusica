package com.mycompany.projetotocadordemusica;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

public final class BibliotecaLocal {

    private static final String REGISTRO_DOWNLOAD = ".biblioteca-baixada";
    private static final String REGISTRO_EXEMPLO = ".exemplo-instalado";
    private static final String RECURSO_EXEMPLO = "/Musicas Pré-Definidas/rickroll.mp3";

    private BibliotecaLocal() {
    }

    static Path pastaPadrao() {
        return Path.of(System.getProperty("user.home"), "MusicasPlayIt");
    }

    static void instalarFaixaDeExemplo() throws IOException {
        Path registro = pastaPadrao().resolve(REGISTRO_EXEMPLO);
        if (Files.isRegularFile(registro)) {
            return;
        }

        Path destino = caminhoFaixaDeExemplo();
        Files.createDirectories(destino.getParent());
        if (!Files.isRegularFile(destino)) {
            Path temporario = Files.createTempFile(destino.getParent(), ".playit-", ".tmp");
            try {
                converterExemploParaWav(temporario);
                Files.move(temporario, destino);
            } catch (FileAlreadyExistsException ex) {
                if (!Files.isRegularFile(destino)) {
                    throw ex;
                }
            } finally {
                Files.deleteIfExists(temporario);
            }
        }
        registrar(registro);
    }

    static boolean ehFaixaDeExemplo(Path arquivo) {
        return caminhoFaixaDeExemplo().equals(arquivo.toAbsolutePath().normalize());
    }

    private static Path caminhoFaixaDeExemplo() {
        return pastaPadrao().toAbsolutePath().normalize().resolve("Exemplos do PlayIt").resolve("Rickroll.wav");
    }

    private static void converterExemploParaWav(Path destino) throws IOException {
        try (var recurso = BibliotecaLocal.class.getResourceAsStream(RECURSO_EXEMPLO)) {
            if (recurso == null) {
                throw new IOException("Faixa de exemplo ausente no aplicativo.");
            }
            try (var entrada = new BufferedInputStream(recurso);
                    AudioInputStream mp3 = AudioSystem.getAudioInputStream(entrada)) {
                AudioFormat origem = mp3.getFormat();
                AudioFormat pcm = new AudioFormat(origem.getSampleRate(), 16, origem.getChannels(), true, false);
                try (AudioInputStream wav = AudioSystem.getAudioInputStream(pcm, mp3)) {
                    AudioSystem.write(wav, AudioFileFormat.Type.WAVE, destino.toFile());
                }
            }
        } catch (UnsupportedAudioFileException | IllegalArgumentException ex) {
            throw new IOException("Não foi possível converter a faixa de exemplo para WAV.", ex);
        }
    }

    public static boolean downloadRegistrado(Path pasta) {
        return Files.isRegularFile(pasta.resolve(REGISTRO_DOWNLOAD));
    }

    public static void registrarDownload(Path pasta) throws IOException {
        registrar(pasta.resolve(REGISTRO_DOWNLOAD));
    }

    private static void registrar(Path arquivo) throws IOException {
        try {
            Files.createFile(arquivo);
        } catch (FileAlreadyExistsException ex) {
            if (!Files.isRegularFile(arquivo)) {
                throw ex;
            }
        }
    }

    public static Path resolverArquivo(Path pasta, String nome) throws IOException {
        if (nome == null || nome.isBlank() || nome.equals(".") || nome.equals("..")
                || nome.indexOf('/') >= 0 || nome.indexOf('\\') >= 0) {
            throw new IOException("Informe apenas o nome do arquivo, sem pastas.");
        }
        try {
            Path arquivo = Path.of(nome);
            if (arquivo.getRoot() != null || arquivo.getNameCount() != 1) {
                throw new IOException("Nome de arquivo inválido.");
            }
            return pasta.resolve(arquivo);
        } catch (InvalidPathException ex) {
            throw new IOException("Nome de arquivo inválido.", ex);
        }
    }

    public static Path copiarFaixa(Path origem, Path pasta) throws IOException {
        Path destino = resolverArquivo(pasta, origem.getFileName().toString());
        if (Files.exists(destino)) {
            throw new FileAlreadyExistsException(destino.getFileName().toString());
        }
        Path temporario = Files.createTempFile(pasta, ".playit-", ".tmp");
        try {
            Files.copy(origem, temporario, StandardCopyOption.REPLACE_EXISTING);
            return Files.move(temporario, destino);
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    public static Path renomearFaixa(Path origem, String novoNome) throws IOException {
        String nomeAtual = origem.getFileName().toString();
        String extensao = nomeAtual.substring(nomeAtual.lastIndexOf('.'));
        String nome = novoNome.strip();
        if (nome.regionMatches(true, nome.length() - extensao.length(), extensao, 0, extensao.length())) {
            nome = nome.substring(0, nome.length() - extensao.length()).strip();
        }
        Path pasta = origem.toAbsolutePath().getParent();
        resolverArquivo(pasta, nome);
        Path destino = resolverArquivo(pasta, nome + extensao);
        if (destino.getFileName().toString().equals(nomeAtual)) {
            return origem;
        }

        return Files.move(origem, destino);
    }

    public static Path gravarFaixa(Path pasta, String nome, byte[] dados) throws IOException {
        Path destino = resolverArquivo(pasta, nome);
        if (Files.isRegularFile(destino)) {
            return destino;
        }
        Path temporario = Files.createTempFile(pasta, ".playit-", ".tmp");
        try {
            Files.write(temporario, dados);
            return Files.move(temporario, destino);
        } catch (FileAlreadyExistsException ex) {
            if (!Files.isRegularFile(destino)) {
                throw ex;
            }
            return destino;
        } finally {
            Files.deleteIfExists(temporario);
        }
    }
}
