package com.mycompany.projetotocadordemusica;

import java.util.ArrayList;
import java.util.List;

/** Fila de reprodução compartilhada entre a interface e o Tocador. */
public class ListaReproducao {

    private final List<Musica> musicas = new ArrayList<>();
    private int indiceAtual;

    public void adicionarMusica(Musica musica) {
        if (musica != null && Musica.ehArquivoAudio(musica.getArquivoAudio())) musicas.add(musica);
    }

    public void definirMusicas(List<Musica> novasMusicas) {
        musicas.clear();
        if (novasMusicas != null) {
            for (Musica musica : novasMusicas) {
                if (musica != null && Musica.ehArquivoAudio(musica.getArquivoAudio())) musicas.add(musica);
            }
        }
        indiceAtual = 0;
    }

    public Musica getMusicaAtual() {
        return musicas.isEmpty() || indiceAtual < 0 || indiceAtual >= musicas.size()
                ? null : musicas.get(indiceAtual);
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

    public List<Musica> getMusicas() { return new ArrayList<>(musicas); }
    public int getIndiceAtual() { return indiceAtual; }
    public void setIndiceAtual(int indice) {
        if (indice >= 0 && indice < musicas.size()) indiceAtual = indice;
    }
    public boolean estaVazia() { return musicas.isEmpty(); }
}
