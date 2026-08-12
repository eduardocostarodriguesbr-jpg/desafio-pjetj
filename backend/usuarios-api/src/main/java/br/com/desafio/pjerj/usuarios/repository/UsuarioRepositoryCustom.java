package br.com.desafio.pjerj.usuarios.repository;

import java.util.List;

import br.com.desafio.pjerj.usuarios.dto.UsuarioResponse;

public interface UsuarioRepositoryCustom {

    List<UsuarioResponse> buscarUsuariosPorOrigem(String origem);
}