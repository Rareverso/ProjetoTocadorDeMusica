package com.mycompany.projetotocadordemusica;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class Cadastro {

    @Autowired
    private UsuarioRepository repo;

    public boolean executar(Usuario novoUsuario) {
        if (novoUsuario == null || novoUsuario.getSenha() == null
                || novoUsuario.getSenha().isEmpty()) {
            System.out.println("Erro: os dados do usuario estao incompletos.");
            return false;
        }

        String perfil = ValidadorPerfil.normalizar(novoUsuario.getPerfil());
        if (!ValidadorPerfil.ehValido(perfil)) {
            System.out.println("Erro: " + ValidadorPerfil.mensagemRegra());
            return false;
        }

        novoUsuario.setPerfil(perfil);

        if (repo.existsById(perfil)) {
            System.out.println("Erro: esse perfil ja existe!");
            return false;
        }

        repo.save(novoUsuario);
        System.out.println("Usuario salvo com sucesso!");
        return true;
    }
}
