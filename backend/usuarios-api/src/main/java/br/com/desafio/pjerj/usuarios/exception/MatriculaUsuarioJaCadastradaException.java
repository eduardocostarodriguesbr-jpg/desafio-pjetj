package br.com.desafio.pjerj.usuarios.exception;

public class MatriculaUsuarioJaCadastradaException
        extends RuntimeException {

    public MatriculaUsuarioJaCadastradaException(
            String matricula) {

        super(
                "A matrícula informada já está cadastrada: "
                        + matricula
        );
    }
}