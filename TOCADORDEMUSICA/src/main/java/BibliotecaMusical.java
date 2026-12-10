
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.awt.Desktop;
import java.io.IOException;

public class BibliotecaMusical {

    // Lista que guarda as músicas encontradas
    private List<Musica> musicas;

    // Construtor
    public BibliotecaMusical() {
        musicas = new ArrayList<>();
    }

    // Carrega as músicas da pasta escolhida
    public List<Musica> carregarPasta(String pasta) {
        musicas.clear();

        File diretorio = new File(pasta);

        if (!diretorio.isDirectory()) {
            System.out.println("Erro: pasta não encontrada.");
            return musicas;
        }

        procurarMusicas(diretorio);

        return musicas;
    }

    // Procura músicas nas pastas e subpastas
    private void procurarMusicas(File pasta) {
        File[] arquivos = pasta.listFiles();

        if (arquivos == null) {
            return;
        }

        for (File arquivo : arquivos) {

            // Se encontrar uma pasta, entra nela
            if (arquivo.isDirectory()) {
                procurarMusicas(arquivo);
            } else {
                String nome = arquivo.getName().toLowerCase();

                // Verifica se o arquivo é MP3 ou WAV
                if (nome.endsWith(".mp3")
                        || nome.endsWith(".wav")) {

                    Musica musica = new Musica(
                            arquivo.getName(),
                            arquivo.getAbsolutePath(),
                            nome.substring(nome.lastIndexOf('.') + 1)
                    );

                    musicas.add(musica);
                }
            }
        }
    }

    // Lista as músicas encontradas
    public void listarMusicas() {
        if (musicas.isEmpty()) {
            System.out.println("Nenhuma música encontrada.");
            return;
        }

        for (Musica musica : musicas) {
            System.out.println("Nome: " + musica.getNome());
            System.out.println("Caminho: " + musica.getCaminho());
            System.out.println("Formato: " + musica.getFormato());
            System.out.println("------------------------------");
        }
    }

    // Retorna a quantidade de músicas
    public int quantidadeMusicas() {
        return musicas.size();
    }

    // Retorna uma cópia da lista de músicas
    public List<Musica> getMusicas() {
        return new ArrayList<>(musicas);
    }
    // Abre uma música no computador   

    public void reproduzirMusica(Musica musica) {
        if (musica == null) {
            return;
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(new File(musica.getCaminho()));
            } else {
                System.out.println("Erro: Sistema não suporta a abertura automática de arquivos.");
            }
        } catch (IOException e) {
            System.out.println("Erro ao tentar tocar a música: " + e.getMessage());
        }
    }

// Busca músicas pelo nome
    public List<Musica> buscarPorNome(String termoBusca) {
        List<Musica> resultados = new ArrayList<>();
        for (Musica musica : musicas) {
            if (musica.getNome().toLowerCase().contains(termoBusca.toLowerCase())) {
                resultados.add(musica);
            }
        }
        return resultados;
    }
}// FIM DA CLASSE BibliotecaMusical

