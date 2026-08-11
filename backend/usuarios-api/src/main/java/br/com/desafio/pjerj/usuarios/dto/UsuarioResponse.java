package br.com.desafio.pjerj.usuarios.dto;

import java.time.LocalDate;

public class UsuarioResponse {

    private Long id;
    private String nome;
    private String matricula;
    private LocalDate dataNascimento;
    private String email;
    private String origem;
    private String tipoUsuario;

    public UsuarioResponse() {
    }

    public UsuarioResponse(
            Long id,
            String nome,
            String matricula,
            LocalDate dataNascimento,
            String email,
            String origem,
            String tipoUsuario) {

        this.id = id;
        this.nome = nome;
        this.matricula = matricula;
        this.dataNascimento = dataNascimento;
        this.email = email;
        this.origem = origem;
        this.tipoUsuario = tipoUsuario;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getEmail() {
        return email;
    }

    public String getOrigem() {
        return origem;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }
}