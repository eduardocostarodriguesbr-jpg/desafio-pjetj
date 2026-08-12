package br.com.desafio.pjerj.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "TipoUsuarioResponse",
        description = "Tipo de usuário disponível na tabela de domínio"
)
public record TipoUsuarioResponse(

        @Schema(
                description = "Código da origem",
                example = "F"
        )
        String origem,

        @Schema(
                description = "Descrição do tipo de usuário",
                example = "Funcionário"
        )
        String descricao
) {
}