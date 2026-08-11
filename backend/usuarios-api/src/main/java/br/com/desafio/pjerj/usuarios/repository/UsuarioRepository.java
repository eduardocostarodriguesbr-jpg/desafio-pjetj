package br.com.desafio.pjerj.usuarios.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

import br.com.desafio.pjerj.usuarios.entity.Usuario;
import br.com.desafio.pjerj.usuarios.repository.projection.UsuarioOrigemProjection;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    @Procedure(procedureName = "buscar_usuarios_por_origem")
    List<UsuarioOrigemProjection> buscarUsuariosPorOrigem(
            @Param("p_origem") String origem);
}