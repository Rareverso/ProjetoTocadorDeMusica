package com.mycompany.projetotocadordemusica;

import com.formdev.flatlaf.FlatDarkLaf;

/** Ponto de entrada do aplicativo PlayIt. */
public final class Main {

    private Main() {
        // Classe de entrada: não deve ser instanciada.
    }

    public static void main(String[] args) {
        FlatDarkLaf.setup();
        InicializadorJanelaPlayIt.Main(args);
    }
}
