package com.mycompany.projetotocadordemusica;

import java.io.File;
import java.util.function.Consumer;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineEvent;
import javax.swing.SwingUtilities;

/** Motor de áudio do PlayIt. Mantém a posição ao pausar e aceita WAV e MP3 com o SPI incluído no Maven. */
public class Tocador {

    private final ListaReproducao lista;
    private Clip clip;
    private Musica musicaCarregada;
    private Consumer<String> aoOcorrerErro = mensagem -> System.err.println(mensagem);
    private Consumer<Musica> aoTerminar = musica -> { };
    private boolean fechando;

    public Tocador(ListaReproducao lista) {
        if (lista == null) throw new IllegalArgumentException("A lista de reprodução não foi informada.");
        this.lista = lista;
    }

    public void setAoOcorrerErro(Consumer<String> callback) {
        aoOcorrerErro = callback == null ? mensagem -> System.err.println(mensagem) : callback;
    }

    public void setAoTerminar(Consumer<Musica> callback) {
        aoTerminar = callback == null ? musica -> { } : callback;
    }

    /** Inicia a faixa atual ou retoma do ponto em que foi pausada. */
    public void play() {
        Musica atual = lista.getMusicaAtual();
        if (atual == null) return;
        File arquivo = atual.getArquivoAudio();
        if (!Musica.ehArquivoAudio(arquivo)) {
            aoOcorrerErro.accept("Selecione um arquivo WAV ou MP3 existente.");
            return;
        }
        try {
            if (clip != null && atual.equals(musicaCarregada)) {
                if (!clip.isRunning()) clip.start();
                return;
            }
            fechar();
            Clip novoClip = abrirClip(arquivo);
            novoClip.addLineListener(evento -> {
                if (evento.getType() == LineEvent.Type.STOP
                        && !fechando
                        && clip == novoClip
                        && novoClip.getMicrosecondLength() > 0
                        && novoClip.getMicrosecondPosition() >= novoClip.getMicrosecondLength()) {
                    SwingUtilities.invokeLater(() -> aoTerminar.accept(atual));
                }
            });
            clip = novoClip;
            musicaCarregada = atual;
            clip.start();
        } catch (Exception erro) {
            fechar();
            aoOcorrerErro.accept("Não foi possível reproduzir '" + arquivo.getName() + "': " + erro.getMessage());
        }
    }

    private Clip abrirClip(File arquivo) throws Exception {
        try (AudioInputStream entrada = AudioSystem.getAudioInputStream(arquivo)) {
            AudioFormat formato = entrada.getFormat();
            AudioInputStream pcm = entrada;
            if (formato.getEncoding() != AudioFormat.Encoding.PCM_SIGNED
                    || formato.getSampleSizeInBits() != 16) {
                AudioFormat convertido = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        formato.getSampleRate(), 16, formato.getChannels(),
                        formato.getChannels() * 2, formato.getSampleRate(), false);
                pcm = AudioSystem.getAudioInputStream(convertido, entrada);
            }
            try (AudioInputStream fluxo = pcm) {
                DataLine.Info informacao = new DataLine.Info(Clip.class, fluxo.getFormat());
                Clip novo = (Clip) AudioSystem.getLine(informacao);
                try {
                    novo.open(fluxo);
                    return novo;
                } catch (Exception erro) {
                    novo.close();
                    throw erro;
                }
            }
        }
    }

    /** Pausa sem fechar o Clip, preservando a posição atual. */
    public void pause() {
        if (clip != null && clip.isRunning()) clip.stop();
    }

    public void fechar() {
        fechando = true;
        if (clip != null) {
            try { clip.stop(); } catch (Exception ignorado) { }
            clip.close();
            clip = null;
        }
        musicaCarregada = null;
        fechando = false;
    }

    public void tocarProximaAgora() {
        fechar();
        if (lista.obterProxima() != null) play();
    }

    public void tocarAnteriorAgora() {
        fechar();
        if (lista.obterAnterior() != null) play();
    }

    public boolean isTocando() { return clip != null && clip.isRunning(); }
    public boolean isCarregado() { return clip != null; }

    public long getSegundosAtuais() {
        return clip == null ? 0 : clip.getMicrosecondPosition() / 1_000_000;
    }

    public long getSegundosTotais() {
        return clip == null ? 0 : clip.getMicrosecondLength() / 1_000_000;
    }
}
