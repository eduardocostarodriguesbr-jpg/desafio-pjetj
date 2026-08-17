package br.com.desafio.pjerj.usuarios.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.desafio.pjerj.usuarios.dto.UsuarioRequest;
import br.com.desafio.pjerj.usuarios.dto.UsuarioResponse;
import br.com.desafio.pjerj.usuarios.dto.UsuarioStatusRequest;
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
        description = "Operações para manutenção e consulta de usuários"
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
            description = "Busca um usuário pelo identificador único."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuário encontrado"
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

        return ResponseEntity.ok(
                usuarioService.buscarPorId(id));
    }

    @Operation(
            summary = "Atualizar usuário",
            description = """
                    Atualiza os dados cadastrais de um usuário existente.

                    A situação ativo/inativo não é alterada
                    por esta operação.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuário atualizado com sucesso"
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
                    responseCode = "404",
                    description = "Usuário não encontrado"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> atualizar(
            @Parameter(
                    description = "Identificador único do usuário",
                    example = "3",
                    required = true
            )
            @PathVariable
            Long id,

            @Valid
            @RequestBody
            UsuarioRequest request) {

        return ResponseEntity.ok(
                usuarioService.atualizar(
                        id,
                        request));
    }

    @Operation(
            summary = "Alterar status do usuário",
            description = """
                    Ativa ou inativa um usuário existente sem
                    remover o registro da base de dados.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Status do usuário alterado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Status inválido"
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
    @PatchMapping("/{id}/status")
    public ResponseEntity<UsuarioResponse> alterarStatus(
            @Parameter(
                    description = "Identificador único do usuário",
                    example = "3",
                    required = true
            )
            @PathVariable
            Long id,

            @Valid
            @RequestBody
            UsuarioStatusRequest request) {

        return ResponseEntity.ok(
                usuarioService.alterarStatus(
                        id,
                        request.getAtivo()));
    }

    @Operation(
            summary = "Pesquisar usuários",
            description = """
                    Pesquisa usuários utilizando filtros opcionais.

                    A paginação e ordenação podem ser controladas
                    pelos parâmetros page, size e sort.

                    Exemplos:
                    page=0
                    size=10
                    sort=nome,asc
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Pesquisa realizada com sucesso"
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
    @GetMapping("/pesquisa")
    public ResponseEntity<Page<UsuarioResponse>> pesquisar(
            @Parameter(
                    description = "Nome ou parte do nome do usuário",
                    example = "Eduardo"
            )
            @RequestParam(required = false)
            String nome,

            @Parameter(
                    description = "Matrícula ou parte da matrícula",
                    example = "12345"
            )
            @RequestParam(required = false)
            String matricula,

            @Parameter(
                    description = "E-mail ou parte do e-mail",
                    example = "eduardo"
            )
            @RequestParam(required = false)
            String email,

            @Parameter(
                    description = "Código da origem do usuário",
                    example = "M"
            )
            @RequestParam(required = false)
            String origem,

            @Parameter(
                    description = "Status do usuário",
                    example = "true"
            )
            @RequestParam(required = false)
            Boolean ativo,

            @ParameterObject
            @PageableDefault(
                    size = 10,
                    sort = "nome"
            )
            Pageable pageable) {

        Page<UsuarioResponse> response =
                usuarioService.pesquisar(
                        nome,
                        matricula,
                        email,
                        origem,
                        ativo,
                        pageable);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Consultar usuários por origem",
            description = """
                    Retorna usuários de acordo com a origem informada.

                    Esta consulta utiliza a procedure Oracle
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
                    description = "Código da origem do usuário",
                    example = "M",
                    required = true
            )
            @RequestParam
            String origem) {

        return ResponseEntity.ok(
                usuarioService.buscarPorOrigem(origem));
    }
}