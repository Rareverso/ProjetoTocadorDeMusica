package com.exemplo;

import com.mycompany.projetotocadordemusica.ReprodutorWavLinux;
import com.mycompany.projetotocadordemusica.VolumeAudio;
import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Tocador {

    private final ListaReproducao lista;
    private final Consumer<String> aoFalhar;
    private final Consumer<Musica> aoReproduzir;
    private Clip clip;
    private ReprodutorWavLinux reprodutorWav;
    private Musica musicaCarregada;
    private final Timer temporizadorProxima = new Timer(5000, e -> iniciarAvancoAutomatico());
    private boolean faixaTerminou;
    private boolean pausado;
    // O valor -1 indica que não há uma tentativa de avanço automático em curso.
    private int faixasRestantesNoAvanco = -1;
    private boolean reproducaoAutomatica = true;
    private int volume = VolumeAudio.VOLUME_PADRAO;

    public Tocador(ListaReproducao lista) {
        this(lista, mensagem -> {});
    }

    Tocador(ListaReproducao lista, Consumer<String> aoFalhar) {
        this(lista, aoFalhar, musica -> {});
    }

    Tocador(ListaReproducao lista, Consumer<String> aoFalhar, Consumer<Musica> aoReproduzir) {
        this.lista = lista;
        this.aoFalhar = aoFalhar;
        this.aoReproduzir = aoReproduzir;
        temporizadorProxima.setRepeats(false);
    }

    public void play() {
        faixasRestantesNoAvanco = -1;
        reproduzir(true);
    }

    private boolean reproduzir(boolean exibirFalha) {
        Musica atual = lista.getMusicaAtual();
        if (atual == null) return false;

        temporizadorProxima.stop();
        faixaTerminou = false;
        pausado = false;
        try {
            if (!atual.equals(musicaCarregada)) {
                fecharFaixa();
                carregar(atual.getArquivoAudio());
                aplicarVolume();
                musicaCarregada = atual;
            }

            if (reprodutorWav != null) {
                reprodutorWav.play();
            } else {
                if (clip.getFramePosition() >= clip.getFrameLength()) {
                    clip.setFramePosition(0);
                }
                clip.start();
            }
        } catch (Exception e) {
            fecharFaixa();
            String erro = registrarFalha(atual, e.getMessage());
            if (exibirFalha && Musica.temExtensaoWav(atual.getNome())) {
                aoFalhar.accept(erro);
            }
            return false;
        }
        aoReproduzir.accept(atual);
        return true;
    }

    private void carregar(File arquivo)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        try {
            clip = AudioSystem.getClip();
            try (AudioInputStream audio = AudioSystem.getAudioInputStream(arquivo)) {
                VolumeAudio.abrirClip(clip, audio);
            }
        } catch (IllegalArgumentException | LineUnavailableException | UnsupportedAudioFileException ex) {
            if (!Musica.temExtensaoWav(arquivo.getName()) || !"Linux".equals(System.getProperty("os.name"))) {
                throw ex;
            }
            fecharFaixa();
            try {
                reprodutorWav = new ReprodutorWavLinux(arquivo, this::aoTerminarMusica, this::falhaWav);
            } catch (LinkageError erro) {
                throw new IllegalStateException("A saída alternativa requer GStreamer 1.x e o plugin PulseAudio.", erro);
            }
            return;
        }

        Clip clipCarregado = clip;
        clipCarregado.addLineListener(evento -> {
            if (evento.getType() == LineEvent.Type.STOP) {
                SwingUtilities.invokeLater(() -> {
                    if (clip == clipCarregado && !clipCarregado.isRunning()
                            && evento.getFramePosition() >= clipCarregado.getFrameLength()
                            && clipCarregado.getFramePosition() >= clipCarregado.getFrameLength()) {
                        aoTerminarMusica();
                    }
                });
            }
        });
    }

    private void falhaWav(String mensagem) {
        String erro = registrarFalha(musicaCarregada, mensagem);
        fecharFaixa();
        if (faixasRestantesNoAvanco >= 0) {
            avancarAutomaticamente();
        } else {
            aoFalhar.accept(erro);
        }
    }

    private String registrarFalha(Musica musica, String mensagem) {
        String nome = musica != null ? musica.getNome() : "faixa atual";
        String erro = "Não foi possível reproduzir " + nome + ": " + mensagem;
        System.out.println(erro);
        return erro;
    }

    public void setVolume(int volume) {
        this.volume = Math.clamp(volume, 0, 100);
        aplicarVolume();
    }

    private void aplicarVolume() {
        if (reprodutorWav != null) {
            reprodutorWav.setVolume(volume);
        } else if (clip != null) {
            VolumeAudio.aplicar(clip, volume);
        }
    }

    public void pause() {
        pausado = true;
        faixasRestantesNoAvanco = -1;
        temporizadorProxima.stop();
        if (reprodutorWav != null) {
            reprodutorWav.pause();
        } else if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public void fechar() {
        faixasRestantesNoAvanco = -1;
        fecharFaixa();
    }

    private void fecharFaixa() {
        temporizadorProxima.stop();
        faixaTerminou = false;
        musicaCarregada = null;

        if (reprodutorWav != null) {
            ReprodutorWavLinux reprodutorAnterior = reprodutorWav;
            reprodutorWav = null;
            reprodutorAnterior.fechar();
        }
        if (clip != null) {
            Clip clipAnterior = clip;
            clip = null;
            clipAnterior.close();
        }
    }

    private void aoTerminarMusica() {
        faixaTerminou = true;
        faixasRestantesNoAvanco = -1;
        if (reproducaoAutomatica && !pausado) {
            temporizadorProxima.restart();
        }
    }

    private void iniciarAvancoAutomatico() {
        if (reproducaoAutomatica && faixaTerminou && !pausado) {
            faixasRestantesNoAvanco = lista.getMusicas().size();
            avancarAutomaticamente();
        }
    }

    private void avancarAutomaticamente() {
        // Tenta cada faixa no máximo uma vez por avanço, inclusive quando a lista inteira falha.
        while (faixasRestantesNoAvanco > 0) {
            faixasRestantesNoAvanco--;
            fecharFaixa();
            Musica proxima = lista.obterProxima();
            if (proxima == null) {
                break;
            }
            if (Musica.temExtensaoWav(proxima.getNome()) && reproduzir(false)) {
                return;
            }
        }
        faixasRestantesNoAvanco = -1;
        aoFalhar.accept("A reprodução automática parou porque nenhuma faixa WAV pôde ser aberta.");
    }

    public void tocarProximaAgora() {
        fechar();
        lista.obterProxima();
        play();
    }

    public void tocarAnteriorAgora() {
        fechar();
        lista.obterAnterior();
        play();
    }

    public boolean isTocando() {
        return reprodutorWav != null ? reprodutorWav.isTocando() : clip != null && clip.isRunning();
    }

    public void setReproducaoAutomatica(boolean ativa) {
        this.reproducaoAutomatica = ativa;
        if (!ativa) {
            faixasRestantesNoAvanco = -1;
            temporizadorProxima.stop();
        } else if (faixaTerminou && !pausado) {
            temporizadorProxima.restart();
        }
    }

    String getCaminhoCarregado() {
        return musicaCarregada != null ? musicaCarregada.getCaminho() : null;
    }

    void posicionar(String faixa, long milissegundos) {
        if (faixa == null || !faixa.equals(getCaminhoCarregado())) {
            return;
        }
        long duracao = getMilissegundosTotais();
        if (duracao <= 0) {
            return;
        }

        long novaPosicao = Math.clamp(milissegundos, 0, duracao);
        if (reprodutorWav != null) {
            if (!reprodutorWav.posicionar(novaPosicao, duracao)) {
                return;
            }
        } else if (clip != null) {
            boolean tocando = clip.isRunning();
            if (tocando) {
                clip.stop();
            }
            clip.setMicrosecondPosition(novaPosicao == duracao ? clip.getMicrosecondLength() : novaPosicao * 1000);
            if (tocando) {
                clip.start();
            }
        }

        temporizadorProxima.stop();
        faixaTerminou = false;
    }

    public long getMilissegundosAtuais() {
        if (reprodutorWav != null) return reprodutorWav.getMilissegundosAtuais();
        if (clip == null) return 0;
        return clip.getMicrosecondPosition() / 1000;
    }

    public long getMilissegundosTotais() {
        if (reprodutorWav != null) return reprodutorWav.getMilissegundosTotais();
        if (clip == null) return 0;
        return clip.getMicrosecondLength() / 1000;
    }

    public long getSegundosAtuais() {
        return getMilissegundosAtuais() / 1000;
    }

    public long getSegundosTotais() {
        return getMilissegundosTotais() / 1000;
    }

    public String getTempoFormatado() {
        long atual = getSegundosAtuais();
        long total = getSegundosTotais();
        return String.format("%02d:%02d / %02d:%02d", atual / 60, atual % 60, total / 60, total % 60);
    }
}
