package com.mycompany.projetotocadordemusica;

import javax.swing.*;

/**
 * Ponto de entrada adaptável do PlayIt.
 * (Inicia a aplicação chamando a janela principal em tela cheia)
 */
public class MainTemporaria {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new JanelaPlayIt("Usuário PlayIt").setVisible(true);
        });
    }
}