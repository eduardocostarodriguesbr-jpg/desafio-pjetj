package br.com.desafio.pjerj.usuarios.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "UsuarioResponse",
        description = "Dados retornados pela API para um usuário"
)
public class UsuarioResponse {

    @Schema(
            description = "Identificador único do usuário",
            example = "3"
    )
    private Long id;

    @Schema(
            description = "Nome completo do usuário",
            example = "Mariana Costa"
    )
    private String nome;

    @Schema(
            description = "Matrícula do usuário. Pode ser nula para alguns tipos",
            example = "123456",
            nullable = true
    )
    private String matricula;

    @Schema(
            description = "Data de nascimento do usuário",
            example = "1995-11-05"
    )
    private LocalDate dataNascimento;

    @Schema(
            description = "E-mail do usuário",
            example = "mariana.costa@exemplo.com"
    )
    private String email;

    @Schema(
            description = "Código da origem do usuário",
            example = "E"
    )
    private String origem;

    @Schema(
            description = "Descrição do tipo de usuário",
            example = "Externo"
    )
    private String tipoUsuario;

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