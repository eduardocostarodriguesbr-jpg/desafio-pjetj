package br.com.desafio.pjerj.usuarios.repository.projection;

import java.time.LocalDate;

public interface UsuarioOrigemProjection {

    Long getId();

    String getNome();

    String getMatricula();

    LocalDate getDataNascimento();

    String getEmail();

    String getOrigem();

    String getTipoUsuario();
}