package com.mycompany.projetotocadordemusica;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import javax.swing.ImageIcon;

/**
 * Centraliza a criação e o gerenciamento das pastas usadas pelo PlayIt,
 * além do carregamento das capas e dos ícones do aplicativo.
 */
public class GerenciadorPastas {

    private static final String NOME_PASTA_PRINCIPAL = "MusicasPlayt";
    private static final String NOME_PASTA_MUSICAS = "musicas";
    private static final String NOME_PASTA_CAPAS = "capas";

    private static final String RESOURCES_IMAGENS = "/imagens/";
    private static final int TOTAL_CAPAS = 5;
    private static final String ICONE_PLAYIT = "PlayIt.png";
    private static final String ICONE_LOGIN = "LoginIcon.png";

    private final Path pastaPrincipal;
    private final Path pastaMusicas;
    private final Path pastaCapas;

    private final Random random = new Random();
    private int ultimaCapa = -1;

    public GerenciadorPastas() throws IOException {
        pastaPrincipal = Paths.get(
                System.getProperty("user.home"),
                NOME_PASTA_PRINCIPAL
        ).toAbsolutePath().normalize();

        Files.createDirectories(pastaPrincipal);

        // As duas pastas padrão ficam dentro da pasta principal.
        pastaMusicas = pastaPrincipal.resolve(NOME_PASTA_MUSICAS);
        pastaCapas = pastaPrincipal.resolve(NOME_PASTA_CAPAS);
        Files.createDirectories(pastaMusicas);
        Files.createDirectories(pastaCapas);
    }

    public Path getPastaPrincipal() {
        return pastaPrincipal;
    }

    public Path getPastaMusicas() {
        return pastaMusicas;
    }

    public Path getPastaCapas() {
        return pastaCapas;
    }

    // Carrega uma imagem localizada em src/main/resources/imagens/.
    private ImageIcon carregarImagem(String nomeArquivo) throws IOException {
        URL url = getClass().getResource(RESOURCES_IMAGENS + nomeArquivo);

        if (url == null) {
            throw new IOException(
                    "Imagem não encontrada em resources: "
                    + RESOURCES_IMAGENS + nomeArquivo
            );
        }

        return new ImageIcon(url);
    }

    // Sorteia uma das capas padrão sem repetir a última capa exibida.
    public ImageIcon mudarCapa() throws IOException {
        int sorteada;

        do {
            sorteada = random.nextInt(TOTAL_CAPAS) + 1;
        } while (sorteada == ultimaCapa);

        ultimaCapa = sorteada;
        return carregarImagem("capa" + sorteada + ".png");
    }

    public ImageIcon getIconePlayIt() throws IOException {
        return carregarImagem(ICONE_PLAYIT);
    }

    public ImageIcon getIconeLogin() throws IOException {
        return carregarImagem(ICONE_LOGIN);
    }

    // Cria uma nova pasta diretamente dentro da pasta principal.
    public Path criarPasta(String nome) throws IOException {
        Path novaPasta = resolverNomeDentroDaPasta(pastaPrincipal, nome);

        if (Files.exists(novaPasta)) {
            throw new IOException("Essa pasta já existe.");
        }

        return Files.createDirectory(novaPasta);
    }

    // Retorna as pastas que estão diretamente dentro da pasta principal.
    public List<Path> listarPastas() throws IOException {
        List<Path> pastas = new ArrayList<>();

        try (Stream<Path> arquivos = Files.list(pastaPrincipal)) {
            arquivos.filter(Files::isDirectory).forEach(pastas::add);
        }

        return pastas;
    }

    // Cria uma subpasta dentro de outra pasta gerenciada pelo PlayIt.
    public Path criarSubpasta(Path pasta, String nomeSubpasta) throws IOException {
        verificarPasta(pasta);
        Path subpasta = resolverNomeDentroDaPasta(pasta, nomeSubpasta);
        return Files.createDirectories(subpasta);
    }

    public boolean pastaExiste(String nome) {
        try {
            Path pasta = resolverNomeDentroDaPasta(pastaPrincipal, nome);
            return Files.isDirectory(pasta);
        } catch (IOException ex) {
            return false;
        }
    }

    // Conta os arquivos existentes na pasta e em suas subpastas.
    public long contarArquivos(Path pasta) throws IOException {
        verificarPasta(pasta);

        try (Stream<Path> arquivos = Files.walk(pasta.toAbsolutePath().normalize())) {
            return arquivos.filter(Files::isRegularFile).count();
        }
    }

    // Move um arquivo entre pastas que pertencem ao diretório do PlayIt.
    public void moverArquivo(Path arquivo, Path destino) throws IOException {
        verificarPasta(destino);

        if (arquivo == null) {
            throw new IOException("Arquivo não informado.");
        }

        Path origem = arquivo.toAbsolutePath().normalize();
        if (!origem.startsWith(pastaPrincipal) || !Files.isRegularFile(origem)) {
            throw new IOException("Arquivo não encontrado dentro da pasta do PlayIt.");
        }

        Path novoCaminho = destino.toAbsolutePath().normalize()
                .resolve(origem.getFileName());

        if (Files.exists(novoCaminho)) {
            throw new IOException("Já existe um arquivo com esse nome no destino.");
        }

        Files.move(origem, novoCaminho);
    }

    // Renomeia uma pasta sem permitir que ela saia da pasta principal.
    public Path renomearPasta(Path pasta, String novoNome) throws IOException {
        verificarPasta(pasta);

        Path caminhoAtual = pasta.toAbsolutePath().normalize();
        if (caminhoAtual.equals(pastaPrincipal)) {
            throw new IOException("A pasta principal não pode ser renomeada por aqui.");
        }

        Path novaPasta = resolverNomeDentroDaPasta(
                caminhoAtual.getParent(), novoNome
        );

        if (Files.exists(novaPasta)) {
            throw new IOException("Já existe uma pasta com esse nome.");
        }

        return Files.move(caminhoAtual, novaPasta);
    }

    // Exclui somente pastas vazias; a pasta principal é protegida.
    public void excluirPastaVazia(Path pasta) throws IOException {
        verificarPasta(pasta);

        Path caminho = pasta.toAbsolutePath().normalize();
        if (caminho.equals(pastaPrincipal)) {
            throw new IOException("A pasta principal não pode ser excluída.");
        }

        try (Stream<Path> arquivos = Files.list(caminho)) {
            if (arquivos.findAny().isPresent()) {
                throw new IOException("A pasta não está vazia.");
            }
        }

        Files.delete(caminho);
    }

    // Confere se o caminho informado é uma pasta existente dentro da pasta principal.
    private void verificarPasta(Path pasta) throws IOException {
        if (pasta == null) {
            throw new IOException("Caminho da pasta não informado.");
        }

        Path caminho = pasta.toAbsolutePath().normalize();
        if (!caminho.startsWith(pastaPrincipal)) {
            throw new IOException("A pasta não pertence ao diretório do MusicasPlayt.");
        }

        if (!Files.isDirectory(caminho)) {
            throw new IOException("Pasta não encontrada.");
        }
    }

    // Resolve nomes sem permitir caminhos absolutos ou acesso a pastas externas.
    private Path resolverNomeDentroDaPasta(Path pastaBase, String nome) throws IOException {
        if (nome == null || nome.isBlank()) {
            throw new IOException("Informe um nome de pasta válido.");
        }

        final Path parte;
        try {
            parte = Paths.get(nome);
        } catch (java.nio.file.InvalidPathException ex) {
            throw new IOException("Nome de pasta inválido.", ex);
        }

        if (parte.isAbsolute() || parte.getNameCount() != 1
                || nome.equals(".") || nome.equals("..")) {
            throw new IOException("Informe apenas o nome da pasta, sem caminhos.");
        }

        Path base = pastaBase.toAbsolutePath().normalize();
        Path resultado = base.resolve(parte).normalize();

        if (!resultado.startsWith(pastaPrincipal) || resultado.equals(pastaPrincipal)) {
            throw new IOException("Caminho inválido.");
        }

        return resultado;
    }

}