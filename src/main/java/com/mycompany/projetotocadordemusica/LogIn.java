package com.mycompany.projetotocadordemusica;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class LogIn {

    @Autowired
    private UsuarioRepository repo;

    public boolean executar(String perfilDigitado, String senhaDigitada) {
        Optional<Usuario> resultado = repo.findByPerfil(perfilDigitado);

        if (resultado.isPresent() && resultado.get().getSenha().equals(senhaDigitada)) {
            
            System.out.println("Log in Executado!");
            return true;
        } else {
            System.out.println("ERRO: Usuário ou senha incorretos.");
            return false;
        }
    }
}
