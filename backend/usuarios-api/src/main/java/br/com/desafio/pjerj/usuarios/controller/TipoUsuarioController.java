package br.com.desafio.pjerj.usuarios.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.desafio.pjerj.usuarios.dto.TipoUsuarioResponse;
import br.com.desafio.pjerj.usuarios.service.TipoUsuarioService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/tipos-usuario")
@Tag(
    name = "Tipos de Usuário",
    description = "Operações para consulta dos tipos de usuário"
)
public class TipoUsuarioController {

    private final TipoUsuarioService tipoUsuarioService;

    public TipoUsuarioController(
            TipoUsuarioService tipoUsuarioService) {
        this.tipoUsuarioService = tipoUsuarioService;
    }

    @GetMapping
    public ResponseEntity<List<TipoUsuarioResponse>> listarTodos() {
        return ResponseEntity.ok(
                tipoUsuarioService.listarTodos()
        );
    }
}