package br.com.desafio.pjerj.usuarios.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;

import br.com.desafio.pjerj.usuarios.dto.TipoUsuarioResponse;
import br.com.desafio.pjerj.usuarios.repository.TipoUsuarioRepository;

@Service
public class TipoUsuarioService {

    private final TipoUsuarioRepository tipoUsuarioRepository;

    public TipoUsuarioService(
            TipoUsuarioRepository tipoUsuarioRepository) {

        this.tipoUsuarioRepository = tipoUsuarioRepository;
    }

    @Cacheable("tiposUsuario")
    public List<TipoUsuarioResponse> listarTodos() {

        return tipoUsuarioRepository
                .findAll()
                .stream()
                .map(tipo -> new TipoUsuarioResponse(
                        tipo.getOrigem(),
                        tipo.getDescricao()))
                .toList();
    }
}