package com.mycompany.projetotocadordemusica;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Usuario {

    @Id
    @Column(length = ValidadorPerfil.TAMANHO_MAXIMO)
    private String perfil;

    private String senha;

    public Usuario() {
    }

    public Usuario(String perfil, String senha) {
        this.perfil = ValidadorPerfil.normalizar(perfil);
        this.senha = senha;
    }

    public void setPerfil(String perfil) {
        this.perfil = ValidadorPerfil.normalizar(perfil);
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getPerfil() {
        return perfil;
    }

    public String getSenha() {
        return senha;
    }
}
