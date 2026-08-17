package br.com.desafio.pjerj.usuarios.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import br.com.desafio.pjerj.usuarios.entity.Usuario;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long>,
                JpaSpecificationExecutor<Usuario>,
                UsuarioRepositoryCustom {

    boolean existsByEmailIgnoreCase(
            String email);

    boolean existsByEmailIgnoreCaseAndIdNot(
            String email,
            Long id);

    boolean existsByMatricula(
            String matricula);

    boolean existsByMatriculaAndIdNot(
            String matricula,
            Long id);
}