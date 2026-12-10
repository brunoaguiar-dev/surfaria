package com.surfaria.autenticacao;

public class CredenciaisInvalidas extends RuntimeException {

    CredenciaisInvalidas() {
        super("Email ou senha inválidos");
    }
}
