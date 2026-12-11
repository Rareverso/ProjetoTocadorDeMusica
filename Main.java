
package com.exemplo;

import com.formdev.flatlaf.FlatDarkLaf;
import com.mycompany.projetotocadordemusica.InicializadorJanelaPlayIt;

public class Main {

    public static void main(String[] args) {

        // Configura o visual escuro antes de abrir as janelas.
        FlatDarkLaf.setup();

        // Inicia o Spring e abre a janela principal do PlayIt.
        InicializadorJanelaPlayIt.main(args);
    }
}
