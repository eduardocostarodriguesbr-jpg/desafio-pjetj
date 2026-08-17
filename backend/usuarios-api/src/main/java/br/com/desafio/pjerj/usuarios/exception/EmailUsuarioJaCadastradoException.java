package br.com.desafio.pjerj.usuarios.exception;

public class EmailUsuarioJaCadastradoException extends RuntimeException {

    public EmailUsuarioJaCadastradoException(String email) {
        super("O e-mail informado já está cadastrado: " + email);
    }
}