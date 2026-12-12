package com.mycompany.projetotocadordemusica;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class BibliotecaLocal {

    private static final String REGISTRO_DOWNLOAD = ".biblioteca-baixada";

    private BibliotecaLocal() {
    }

    public static boolean downloadRegistrado(Path pasta) {
        return Files.isRegularFile(pasta.resolve(REGISTRO_DOWNLOAD));
    }

    public static void registrarDownload(Path pasta) throws IOException {
        try {
            Files.createFile(pasta.resolve(REGISTRO_DOWNLOAD));
        } catch (FileAlreadyExistsException ex) {
            if (!downloadRegistrado(pasta)) {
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
