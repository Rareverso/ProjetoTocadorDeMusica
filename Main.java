package com.exemplo;

import com.mycompany.projetotocadordemusica.InicializadorJanelaPlayIt;
import org.springframework.boot.builder.SpringApplicationBuilder;

public class Main {

    public static void main(String[] args) {
        new SpringApplicationBuilder(InicializadorJanelaPlayIt.class)
                .headless(false)
                .run(args);
    }
}
