
package com.mycompany.projetotocadordemusica;

import com.formdev.flatlaf.FlatDarkLaf;
import org.springframework.boot.builder.SpringApplicationBuilder;

public class Main {

    public static void main(String[] args) {
        FlatDarkLaf.setup();
        new SpringApplicationBuilder(InicializadorJanelaPlayIt.class)
                .headless(false)
                .run(args);
    }
}
