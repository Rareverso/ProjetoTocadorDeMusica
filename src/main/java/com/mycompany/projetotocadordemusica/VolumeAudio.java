package com.mycompany.projetotocadordemusica;

import java.io.IOException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.BooleanControl;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.Line;
import javax.sound.sampled.LineUnavailableException;

public final class VolumeAudio {

    public static final int VOLUME_PADRAO = 100;
    private static final float ATENUACAO_MAXIMA_DB = -45f;

    private VolumeAudio() {
    }

    private static float decibeis(int volume) {
        return ATENUACAO_MAXIMA_DB * (1f - volume / 100f);
    }

    static double amplitude(int volume) {
        return volume == 0 ? 0 : Math.pow(10, decibeis(volume) / 20.0);
    }

    public static void abrirClip(Clip clip, AudioInputStream audio)
            throws IOException, LineUnavailableException {
        AudioFormat formato = audio.getFormat();
        // O Clip padrão do Java Sound oferece ganho e mute para PCM de até 16 bits.
        if (formato.getSampleSizeInBits() > 16 && formato.getChannels() <= 2) {
            AudioFormat pcm = new AudioFormat(
                    formato.getSampleRate(), 16, formato.getChannels(), true, false);
            if (AudioSystem.isConversionSupported(pcm, formato)) {
                try (AudioInputStream convertido = AudioSystem.getAudioInputStream(pcm, audio)) {
                    clip.open(convertido);
                }
                return;
            }
        }

        clip.open(audio);
    }

    public static void aplicar(Line linha, int volume) {
        if (linha.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl ganho = (FloatControl) linha.getControl(FloatControl.Type.MASTER_GAIN);
            ajustar(ganho, volume == 0 ? ganho.getMinimum() : decibeis(volume));
        } else if (linha.isControlSupported(FloatControl.Type.VOLUME)) {
            FloatControl controleVolume = (FloatControl) linha.getControl(FloatControl.Type.VOLUME);
            ajustar(controleVolume, (float) amplitude(volume));
        }

        if (linha.isControlSupported(BooleanControl.Type.MUTE)) {
            BooleanControl mudo = (BooleanControl) linha.getControl(BooleanControl.Type.MUTE);
            mudo.setValue(volume == 0);
        }
    }

    private static void ajustar(FloatControl controle, float valor) {
        controle.setValue(Math.clamp(valor, controle.getMinimum(), controle.getMaximum()));
    }
}
