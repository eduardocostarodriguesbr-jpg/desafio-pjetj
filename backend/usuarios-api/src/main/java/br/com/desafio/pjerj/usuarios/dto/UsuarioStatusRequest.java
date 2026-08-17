package br.com.desafio.pjerj.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(
        name = "UsuarioStatusRequest",
        description = "Dados necessários para alteração do status de um usuário"
)
public class UsuarioStatusRequest {

    @Schema(
            description = "Indica se o usuário deve permanecer ativo",
            example = "false"
    )
    @NotNull
    private Boolean ativo;

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}