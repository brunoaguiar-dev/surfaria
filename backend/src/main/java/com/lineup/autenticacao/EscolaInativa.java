package com.lineup.autenticacao;

public class EscolaInativa extends RuntimeException {

    EscolaInativa() {
        super("Escola desativada. Fale com o administrador da plataforma.");
    }
}
