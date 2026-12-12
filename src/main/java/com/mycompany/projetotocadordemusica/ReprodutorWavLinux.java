package com.mycompany.projetotocadordemusica;

import java.io.File;
import java.util.EnumSet;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import org.freedesktop.gstreamer.Bus;
import org.freedesktop.gstreamer.Element;
import org.freedesktop.gstreamer.ElementFactory;
import org.freedesktop.gstreamer.Format;
import org.freedesktop.gstreamer.Gst;
import org.freedesktop.gstreamer.StateChangeReturn;
import org.freedesktop.gstreamer.elements.PlayBin;
import org.freedesktop.gstreamer.elements.PlayFlags;
import org.freedesktop.gstreamer.event.SeekFlags;

public final class ReprodutorWavLinux {

    private final PlayBin player;
    private boolean tocando;
    private boolean terminou;
    private boolean fechado;
    private volatile long versaoPosicao;

    public ReprodutorWavLinux(File arquivo, Runnable aoTerminar, Consumer<String> aoFalhar) {
        if (!Gst.isInitialized()) {
            Gst.init("PlayIt");
        }

        player = new PlayBin("playit-wav", arquivo.toURI());
        try {
            player.setFlags(EnumSet.of(PlayFlags.AUDIO));
            Element saida = ElementFactory.make("pulsesink", "playit-audio");
            if (saida == null) {
                throw new IllegalStateException("O plugin PulseAudio do GStreamer não está instalado.");
            }
            try {
                player.setAudioSink(saida);
            } finally {
                saida.dispose();
            }

            player.getBus().connect((Bus.EOS) origem -> {
                long versaoNoFim = versaoPosicao;
                SwingUtilities.invokeLater(() -> {
                    if (!fechado && versaoNoFim == versaoPosicao) {
                        tocando = false;
                        terminou = true;
                        aoTerminar.run();
                    }
                });
            });
            player.getBus().connect((Bus.ERROR) (origem, codigo, mensagem)
                    -> SwingUtilities.invokeLater(() -> {
                        if (!fechado) {
                            aoFalhar.accept(mensagem);
                        }
                    }));
        } catch (RuntimeException | LinkageError ex) {
            fechar();
            throw ex;
        }
    }

    public void play() {
        if (terminou) {
            posicionar(0, getMilissegundosTotais());
        }
        if (player.play() == StateChangeReturn.FAILURE) {
            throw new IllegalStateException("O GStreamer não conseguiu iniciar a saída de áudio.");
        }
        tocando = true;
    }

    public boolean posicionar(long milissegundos, long duracao) {
        if (terminou && player.pause() == StateChangeReturn.FAILURE) {
            return false;
        }

        versaoPosicao++;
        boolean aceito = player.seekSimple(Format.TIME, EnumSet.of(SeekFlags.FLUSH, SeekFlags.ACCURATE),
                TimeUnit.MILLISECONDS.toNanos(milissegundos));
        if (aceito) {
            terminou = !tocando && duracao > 0 && milissegundos >= duracao;
        }
        return aceito;
    }

    public void pause() {
        if (tocando) {
            player.pause();
            tocando = false;
        }
    }

    public void setVolume(int volume) {
        player.set("volume", VolumeAudio.amplitude(volume));
    }

    public void fechar() {
        fechado = true;
        tocando = false;
        player.stop();
        player.dispose();
    }

    public boolean isTocando() {
        return tocando;
    }

    public long getMilissegundosAtuais() {
        return terminou ? getMilissegundosTotais() : Math.max(0, player.queryPosition(TimeUnit.MILLISECONDS));
    }

    public long getMilissegundosTotais() {
        return Math.max(0, player.queryDuration(TimeUnit.MILLISECONDS));
    }
}
