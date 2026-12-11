package com.exemplo;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.swing.Timer;

public class Tocador {

    private ListaReproducao lista;
    private Clip clip;
    private Musica musicaCarregada;
    private Timer temporizadorProxima;
    private boolean reproducaoAutomatica = true;

    public Tocador(ListaReproducao lista) {
        this.lista = lista;
    }

    public void play() {
        Musica atual = lista.getMusicaAtual();
        if (atual == null) return;

        cancelarTemporizador();

        try {
            if (clip != null && !atual.equals(musicaCarregada)) {
                fechar();
            }

            if (clip == null) {
                musicaCarregada = atual;
                clip = AudioSystem.getClip();
                clip.open(AudioSystem.getAudioInputStream(atual.getArquivoAudio()));

                clip.addLineListener(evento -> {
                    if (evento.getType() == LineEvent.Type.STOP) {
                        if (clip != null && clip.getMicrosecondPosition() >= clip.getMicrosecondLength()) {
                            aoTerminarMusica();
                        }
                    }
                });
            }
            clip.start();
        } catch (Exception e) {
            System.out.println("Erro ao tocar a música: " + e.getMessage());
            fechar();
        }
    }

    public void pause() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public void fechar() {
        cancelarTemporizador();
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
        musicaCarregada = null;
    }

    private void aoTerminarMusica() {
        if (reproducaoAutomatica) {
            temporizadorProxima = new Timer(5000, e -> tocarProximaAgora());
            temporizadorProxima.setRepeats(false);
            temporizadorProxima.start();
        }
    }

    public void tocarProximaAgora() {
        cancelarTemporizador();
        fechar();
        lista.obterProxima();
        play();
    }

    public void tocarAnteriorAgora() {
        cancelarTemporizador();
        fechar();
        lista.obterAnterior();
        play();
    }

    private void cancelarTemporizador() {
        if (temporizadorProxima != null && temporizadorProxima.isRunning()) {
            temporizadorProxima.stop();
        }
    }

    public boolean isTocando() {
        return clip != null && clip.isRunning();
    }

    public void setReproducaoAutomatica(boolean ativa) {
        this.reproducaoAutomatica = ativa;
        if (!ativa) cancelarTemporizador();
    }

    public long getSegundosAtuais() {
        if (clip == null) return 0;
        return clip.getMicrosecondPosition() / 1_000_000;
    }

    public long getSegundosTotais() {
        if (clip == null) return 0;
        return clip.getMicrosecondLength() / 1_000_000;
    }

    public String getTempoFormatado() {
        long atual = getSegundosAtuais();
        long total = getSegundosTotais();
        return String.format("%02d:%02d / %02d:%02d", atual / 60, atual % 60, total / 60, total % 60);
    }
}
