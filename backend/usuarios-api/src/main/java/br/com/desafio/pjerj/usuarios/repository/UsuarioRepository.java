package br.com.desafio.pjerj.usuarios.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.desafio.pjerj.usuarios.entity.Usuario;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long>,
                UsuarioRepositoryCustom {
}