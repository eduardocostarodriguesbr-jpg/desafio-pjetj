package br.com.desafio.pjerj.usuarios.exception;

public class OrigemUsuarioInvalidaException extends RuntimeException {

    public OrigemUsuarioInvalidaException(String origem) {
        super("Origem de usuário inválida: " + origem);
    }
}