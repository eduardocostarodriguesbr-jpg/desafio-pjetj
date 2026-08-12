package br.com.desafio.pjerj.usuarios.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.desafio.pjerj.usuarios.dto.UsuarioRequest;
import br.com.desafio.pjerj.usuarios.dto.UsuarioResponse;
import br.com.desafio.pjerj.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
@Tag(
        name = "Usuários",
        description = "Operações para cadastro e consulta de usuários"
)
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(
            UsuarioService usuarioService) {

        this.usuarioService = usuarioService;
    }

    @Operation(
            summary = "Cadastrar usuário",
            description = """
                    Cadastra um novo usuário na base de dados.

                    A origem informada deve corresponder a um tipo de usuário
                    existente na tabela de domínio.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuário cadastrado com sucesso",
                    content = @Content(
                            schema = @Schema(
                                    implementation = UsuarioResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou origem inexistente"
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
    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(
            @Valid
            @RequestBody
            UsuarioRequest request) {

        UsuarioResponse response =
                usuarioService.cadastrar(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Buscar usuário por ID",
            description = """
                    Busca um usuário cadastrado a partir do seu identificador único.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuário encontrado",
                    content = @Content(
                            schema = @Schema(
                                    implementation = UsuarioResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não autenticado"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(
            @Parameter(
                    description = "Identificador único do usuário",
                    example = "3",
                    required = true
            )
            @PathVariable
            Long id) {

        UsuarioResponse response =
                usuarioService.buscarPorId(id);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Consultar usuários por origem",
            description = """
                    Retorna a lista de usuários cadastrados de acordo com
                    a origem informada.

                    A consulta é realizada por meio da procedure Oracle
                    buscar_usuarios_por_origem.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Consulta realizada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Origem inválida"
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
    public ResponseEntity<List<UsuarioResponse>> buscarPorOrigem(
            @Parameter(
                    name = "origem",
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
                    example = "E",
                    required = true
            )
            @RequestParam
            String origem) {

        List<UsuarioResponse> response =
                usuarioService.buscarPorOrigem(origem);

        return ResponseEntity.ok(response);
    }
}