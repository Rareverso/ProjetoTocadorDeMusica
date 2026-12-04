package com.projeto;

import java.util.ArrayList;
import java.util.List;

public class ListaReproducao {
    private List<Musica> musicas = new ArrayList<>();
    private int indiceAtual = 0;

    public void adicionarMusica(Musica musica) {
        musicas.add(musica);
    }

    public void definirMusicas(List<Musica> novaLista) {
        this.musicas = novaLista;
        this.indiceAtual = 0;
    }

    public Musica getMusicaAtual() {
        if (musicas == null || musicas.isEmpty()) {
            return null;
        }
        return musicas.get(indiceAtual);
    }

    public void obterProxima() {
        if (!musicas.isEmpty()) {
            indiceAtual = (indiceAtual + 1) % musicas.size();
        }
    }

    public void obterAnterior() {
        if (!musicas.isEmpty()) {
            indiceAtual = (indiceAtual - 1 + musicas.size())
                          % musicas.size();
        }
    }
}