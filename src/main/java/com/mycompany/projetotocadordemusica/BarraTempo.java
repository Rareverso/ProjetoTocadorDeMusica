package com.mycompany.projetotocadordemusica;

import com.formdev.flatlaf.util.UIScale;
import java.awt.Dimension;
import java.util.Locale;
import java.util.Objects;
import java.util.function.ObjLongConsumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;

public final class BarraTempo extends JPanel {

    private static final int ESCALA_PROGRESSO = 1000;
    private final JSlider progresso = new JSlider(0, ESCALA_PROGRESSO, 0);
    private final JLabel tempoDecorrido = new JLabel("00:00", SwingConstants.RIGHT);
    private final JLabel duracaoTotal = new JLabel("00:00");
    private final ObjLongConsumer<String> aoPosicionar;
    private String faixa;
    private String faixaDoArraste;
    private int valorInicialDoArraste;
    private long duracao;
    private boolean atualizando;

    public BarraTempo(ObjLongConsumer<String> aoPosicionar) {
        this.aoPosicionar = aoPosicionar;
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        int espaco = UIScale.scale(8);
        int altura = progresso.getPreferredSize().height;
        progresso.setPreferredSize(new Dimension(UIScale.scale(400), altura));
        progresso.setMinimumSize(new Dimension(UIScale.scale(80), altura));
        progresso.setMaximumSize(progresso.getPreferredSize());
        progresso.setEnabled(false);
        progresso.setToolTipText("Arraste para mudar a posição da faixa");
        progresso.getAccessibleContext().setAccessibleName("Posição da reprodução");
        progresso.addChangeListener(e -> responderAoControle());

        add(Box.createHorizontalGlue());
        add(tempoDecorrido);
        add(Box.createHorizontalStrut(espaco));
        add(progresso);
        add(Box.createHorizontalStrut(espaco));
        add(duracaoTotal);
        add(Box.createHorizontalGlue());
    }

    public void atualizar(String faixa, long posicao, long duracao) {
        this.faixa = faixa;
        this.duracao = Math.max(0, duracao);
        duracaoTotal.setText(formatar(this.duracao));
        if (progresso.getValueIsAdjusting()) {
            return;
        }

        long atual = Math.clamp(posicao, 0, this.duracao);
        progresso.setEnabled(faixa != null && this.duracao > 0);
        atualizando = true;
        try {
            progresso.setValue(this.duracao == 0 ? 0 : (int) (ESCALA_PROGRESSO * (double) atual / this.duracao));
        } finally {
            atualizando = false;
        }
        tempoDecorrido.setText(formatar(atual));
    }

    private void responderAoControle() {
        if (atualizando) {
            return;
        }
        int valor = progresso.getValue();
        long posicao = Math.round(duracao * ((double) valor / ESCALA_PROGRESSO));
        if (progresso.getValueIsAdjusting()) {
            if (faixaDoArraste == null) {
                faixaDoArraste = faixa;
                valorInicialDoArraste = valor;
            }
            if (Objects.equals(faixaDoArraste, faixa)) {
                tempoDecorrido.setText(formatar(posicao));
            }
            return;
        }

        String faixaAlvo = faixaDoArraste == null ? faixa : faixaDoArraste;
        boolean mudou = faixaDoArraste == null || valor != valorInicialDoArraste;
        faixaDoArraste = null;
        if (mudou && duracao > 0 && faixaAlvo != null && faixaAlvo.equals(faixa)) {
            tempoDecorrido.setText(formatar(posicao));
            aoPosicionar.accept(faixaAlvo, posicao);
        }
    }

    private static String formatar(long milissegundos) {
        long segundos = milissegundos / 1000;
        return String.format(Locale.ROOT, "%02d:%02d", segundos / 60, segundos % 60);
    }
}
