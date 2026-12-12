package com.mycompany.projetotocadordemusica;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private Cadastro cadastro;

    @Autowired
    private LogIn login;

    @PostMapping("/cadastro")
    public ResponseEntity<String> cadastrar(@RequestBody Usuario usuario) {
        if (usuario == null || !ValidadorPerfil.ehValido(usuario.getPerfil())) {
            return ResponseEntity.badRequest().body(ValidadorPerfil.mensagemRegra());
        }

        if (usuario.getSenha() == null || usuario.getSenha().isEmpty()) {
            return ResponseEntity.badRequest().body("Informe uma senha.");
        }

        if (cadastro.executar(usuario)) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Usuario cadastrado com sucesso.");
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Nao foi possivel cadastrar. O nome pode ja estar em uso.");
    }

    @PostMapping("/login")
    public ResponseEntity<String> logar(@RequestBody Usuario usuario) {
        if (usuario == null || !ValidadorPerfil.ehValido(usuario.getPerfil())) {
            return ResponseEntity.badRequest().body(ValidadorPerfil.mensagemRegra());
        }

        if (usuario.getSenha() == null || usuario.getSenha().isEmpty()) {
            return ResponseEntity.badRequest().body("Informe a senha.");
        }

        if (login.executar(usuario.getPerfil(), usuario.getSenha())) {
            return ResponseEntity.ok("Login realizado com sucesso.");
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Usuario ou senha incorretos.");
    }
}
