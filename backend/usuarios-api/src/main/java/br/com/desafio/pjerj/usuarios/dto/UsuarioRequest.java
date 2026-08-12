package br.com.desafio.pjerj.usuarios.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(
        name = "UsuarioRequest",
        description = "Dados necessários para cadastro de um usuário"
)
public class UsuarioRequest {

    @Schema(
            description = "Nome completo do usuário",
            example = "João Silva"
    )
    @NotBlank
    @Size(max = 150)
    private String nome;

    @Schema(
            description = "Matrícula do usuário. Pode ser nula para alguns tipos",
            example = "123456"
    )
    @Size(max = 30)
    private String matricula;

    @Schema(
            description = "Data de nascimento do usuário",
            example = "1990-05-20"
    )
    @NotNull
    private LocalDate dataNascimento;

    @Schema(
            description = "E-mail do usuário",
            example = "joao.silva@exemplo.com"
    )
    @NotBlank
    @Email
    @Size(max = 150)
    private String email;

    @Schema(
            description = """
                    Código da origem do usuário.

                    Valores disponíveis:
                    M = Magistrado
                    F = Funcionário
                    T = Terceirizado
                    A = Aposentado
                    P = Pensionista
                    C = Cotista
                    E = Externo
                    """,
            example = "F"
    )
    @NotBlank
    @Size(min = 1, max = 1)
    private String origem;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }
}