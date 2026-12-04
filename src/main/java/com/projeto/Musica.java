package com.projeto;


public class Musica {
  
    private String nome;
    private String caminho;
    private String formato;

    public Musica(String nome, String caminho, String formato) {
        this.nome = nome;
        this.caminho = caminho;
        this.formato = formato;
    }

    public String getNome() {
        return nome;
    }

    public String getCaminho() {
        return caminho;
    }

    public String getFormato() {
        return formato;
    }
} 
    

