package com.mycompany.projetotocadordemusica;

import java.awt.Point;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.Timer;

public final class CentralizacaoJanela {

    private CentralizacaoJanela() {
    }

    public static void centralizar(Window janela) {
        janela.setLocationRelativeTo(null);
        if (System.getenv("WSL_DISTRO_NAME") == null) {
            return;
        }

        // No WSLg, o gerenciador de janelas pode reposicionar a janela ao mapeá-la.
        Point posicaoCentral = janela.getLocation();
        janela.addWindowListener(new WindowAdapter() {
            private int tentativasRestantes = 3;

            @Override
            public void windowOpened(WindowEvent e) {
                Timer centralizar = new Timer(300, null);
                centralizar.addActionListener(evento -> {
                    if (!janela.isShowing() || janela.getLocation().equals(posicaoCentral)
                            || tentativasRestantes-- == 0) {
                        centralizar.stop();
                    } else {
                        janela.setLocation(posicaoCentral);
                    }
                });
                centralizar.start();
            }
        });
    }
}
