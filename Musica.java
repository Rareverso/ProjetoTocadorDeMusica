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

    /**
     * Verifica a extensao pelo nome do arquivo, sem diferenciar maiusculas
     * e minusculas. Este metodo centraliza a regra de formato do PlayIt.
     */
    public static boolean temExtensaoWav(String nomeArquivo) {
        return nomeArquivo != null
                && nomeArquivo.toLowerCase(Locale.ROOT).endsWith(".wav");
    }

    /** Retorna true somente quando o caminho aponta para um arquivo WAV existente. */
    public static boolean ehArquivoWav(File arquivo) {
        return arquivo != null
                && arquivo.isFile()
                && temExtensaoWav(arquivo.getName());
    }

    /** Retorna true para arquivos de áudio WAV ou MP3 existentes. */
    public static boolean ehArquivoAudio(File arquivo) {
        if (arquivo == null || !arquivo.isFile()) return false;
        String nomeArquivo = arquivo.getName().toLowerCase(Locale.ROOT);
        return nomeArquivo.endsWith(".wav") || nomeArquivo.endsWith(".mp3");
    }

    public boolean ehWav() {
        File arquivo = getArquivoAudio();
        return arquivo != null && temExtensaoWav(arquivo.getName());
    }

    public File getArquivoAudio() {
        // O segundo parametro do construtor guarda o caminho completo do audio.
        if (caminho == null || caminho.isBlank()) {
            return nome == null || nome.isBlank() ? null : new File(nome);
        }
        return new File(caminho);
    }
}
