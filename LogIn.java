package com.mycompany.projetotocadordemusica;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class LogIn {

    @Autowired
    private UsuarioRepository repo;

    public boolean executar(String perfilDigitado, String senhaDigitada) {
        String perfil = ValidadorPerfil.normalizar(perfilDigitado);
        if (!ValidadorPerfil.ehValido(perfil)
                || senhaDigitada == null || senhaDigitada.isEmpty()) {
            return false;
        }

        Optional<Usuario> resultado = repo.findByPerfil(perfil);
        if (resultado.isPresent()
                && resultado.get().getSenha() != null
                && resultado.get().getSenha().equals(senhaDigitada)) {
            System.out.println("Log in Executado!");
            return true;
        }

        System.out.println("ERRO: Usuario ou senha incorretos.");
        return false;
    }
}
