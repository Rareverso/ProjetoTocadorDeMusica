package com.projeto;

import java.io.File;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Tocador {
    private ListaReproducao lista;
    private Clip clip;

    public Tocador(ListaReproducao lista) {
        this.lista = lista;
    }

    public void carregarMusicasDaPasta(String caminho) {
        File pasta = new File(caminho);

        if (pasta.exists() && pasta.isDirectory()) {
            File[] arquivos = pasta.listFiles();

            if (arquivos == null) return;

            for (File arquivo : arquivos) {
                if (arquivo.isFile() &&
                    arquivo.getName().toLowerCase().endsWith(".wav")) {

                    Musica m = new Musica(
                        arquivo.getName(),
                        arquivo.getAbsolutePath(),
                        "wav"
                    );

                    this.lista.adicionarMusica(m);
                }
            }
        }
    }

    public void play() {
        Musica atual = lista.getMusicaAtual();

        if (atual == null) return;

        try {
            if (clip == null) {
                clip = AudioSystem.getClip();

                clip.open(AudioSystem.getAudioInputStream(
                    new File(atual.getCaminho())
                ));
            }

            clip.start();

        } catch (Exception e) {
            System.out.println("Erro ao tocar: " + e.getMessage());
        }
    }

    public void pause() {
        if (clip != null) clip.stop();
    }

    private void fechar() {
        if (clip != null) {
            clip.close();
            clip = null;
        }
    }
}