package com.mycompany.projetotocadordemusica;

import java.io.File;
import java.util.Locale;

public class Musica {
  
    private String nome;
    private String caminho;
    private String formato;

    public Musica(String nome, String caminho, String formato) {
        this.nome = nome;
        this.caminho = caminho;
        this.formato = formato;
    }

    public String getNome() {
        return nome;
    }

    public String getCaminho() {
        return caminho;
    }

    public String getFormato() {
        return formato;
    }

    public static boolean temExtensaoWav(String nome) {
        return nome != null && nome.toLowerCase(Locale.ROOT).endsWith(".wav");
    }

    public static boolean ehArquivoWav(File arquivo) {
        return arquivo != null && arquivo.isFile() && temExtensaoWav(arquivo.getName());
    }

    public File getArquivoAudio() {
        // Verifica se o caminho do arquivo foi passado no 3º parâmetro (como no Tocador) ou no 2º
        File arquivo = new File(formato);
        if (arquivo.exists()) {
            return arquivo;
        }
        return new File(caminho);
    }
}
