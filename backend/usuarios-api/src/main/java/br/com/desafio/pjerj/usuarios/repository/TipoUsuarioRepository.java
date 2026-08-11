package br.com.desafio.pjerj.usuarios.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.desafio.pjerj.usuarios.entity.TipoUsuario;

public interface TipoUsuarioRepository
        extends JpaRepository<TipoUsuario, Long> {

    Optional<TipoUsuario> findByOrigem(String origem);
}