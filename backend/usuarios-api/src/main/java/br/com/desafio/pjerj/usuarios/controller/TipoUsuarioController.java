package br.com.desafio.pjerj.usuarios.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.desafio.pjerj.usuarios.dto.TipoUsuarioResponse;
import br.com.desafio.pjerj.usuarios.service.TipoUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/tipos-usuario")
@Tag(
        name = "Tipos de Usuário",
        description = "Operações para consulta dos tipos de usuário disponíveis"
)
public class TipoUsuarioController {

    private final TipoUsuarioService tipoUsuarioService;

    public TipoUsuarioController(
            TipoUsuarioService tipoUsuarioService) {

        this.tipoUsuarioService = tipoUsuarioService;
    }

    @Operation(
            summary = "Listar tipos de usuário",
            description = """
                    Retorna todos os tipos de usuário disponíveis
                    na tabela de domínio.

                    Esses dados são utilizados pelo frontend para
                    preencher dinamicamente o campo de seleção de origem.

                    Como se trata de uma informação de domínio com baixa
                    frequência de alteração, o resultado é armazenado
                    em cache após a primeira consulta.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Tipos de usuário retornados com sucesso",
                    content = @Content(
                            schema = @Schema(
                                    implementation = TipoUsuarioResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não autenticado"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor"
            )
    })
    @GetMapping
    public ResponseEntity<List<TipoUsuarioResponse>> listarTodos() {

        return ResponseEntity.ok(
                tipoUsuarioService.listarTodos()
        );
    }
}