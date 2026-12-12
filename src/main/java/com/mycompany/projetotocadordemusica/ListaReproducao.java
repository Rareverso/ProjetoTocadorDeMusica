package com.mycompany.projetotocadordemusica;

import java.util.ArrayList;
import java.util.List;

public class ListaReproducao {

    private List<Musica> musicas;
    private int indiceAtual;

    public ListaReproducao() {
        this.musicas = new ArrayList<>();
        this.indiceAtual = 0;
    }

    public void adicionarMusica(Musica musica) {
        if (musica != null) {
            musicas.add(musica);
        }
    }

    public void definirMusicas(List<Musica> novasMusicas) {
        this.musicas = new ArrayList<>(novasMusicas);
        this.indiceAtual = 0;
    }

    public Musica getMusicaAtual() {
        if (musicas.isEmpty()) return null;
        return musicas.get(indiceAtual);
    }

    public Musica obterProxima() {
        if (musicas.isEmpty()) return null;
        indiceAtual = (indiceAtual + 1) % musicas.size();
        return musicas.get(indiceAtual);
    }

    public Musica obterAnterior() {
        if (musicas.isEmpty()) return null;
        indiceAtual = (indiceAtual - 1 + musicas.size()) % musicas.size();
        return musicas.get(indiceAtual);
    }

    public Musica getProximaMusica() {
        if (musicas == null || musicas.isEmpty()) return null;
        int proximoIndice = (indiceAtual + 1) % musicas.size();
        return musicas.get(proximoIndice);
    }

    public List<Musica> getMusicas() {
        return new ArrayList<>(musicas);
    }

    public int getIndiceAtual() {
        return indiceAtual;
    }

    public void setIndiceAtual(int indice) {
        if (indice >= 0 && indice < musicas.size()) {
            this.indiceAtual = indice;
        }
    }

    public boolean estaVazia() {
        return musicas.isEmpty();
    }
}
