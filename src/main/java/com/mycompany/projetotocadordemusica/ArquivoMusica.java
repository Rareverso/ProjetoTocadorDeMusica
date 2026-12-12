package com.mycompany.projetotocadordemusica;
import jakarta.persistence.*;
@Entity
public class ArquivoMusica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //dá um numero pro wav
    private String nome; //dá um nome pro wav
@Column(columnDefinition = "BYTEA")
private byte[] dados; //guarda o wav dentro da variavel
    
    public ArquivoMusica() {}
    
    public ArquivoMusica(String nome, byte[] dados){
        this.nome = nome;
        this.dados = dados;
    }
    
    public Long getId(){
        return id;
    }
    
    public String getNome(){
        return nome;
    }
    
    public void setNome(String nome){
        this.nome = nome;
    }
    public byte[] getDados(){
        return dados;
    }
    
    public void setDados(byte[] dados){
        this.dados = dados;
    }
}
