package br.com.desafio.pjerj.usuarios.specification;

import org.springframework.data.jpa.domain.Specification;

import br.com.desafio.pjerj.usuarios.entity.Usuario;

public final class UsuarioSpecification {

    private UsuarioSpecification() {
    }

    public static Specification<Usuario> nomeContem(
            String nome) {

        return (root, query, criteriaBuilder) -> {

            if (nome == null || nome.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("nome")),
                    "%" + nome.trim().toLowerCase() + "%");
        };
    }

    public static Specification<Usuario> matriculaContem(
            String matricula) {

        return (root, query, criteriaBuilder) -> {

            if (matricula == null || matricula.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("matricula")),
                    "%" + matricula.trim().toLowerCase() + "%");
        };
    }

    public static Specification<Usuario> emailContem(
            String email) {

        return (root, query, criteriaBuilder) -> {

            if (email == null || email.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("email")),
                    "%" + email.trim().toLowerCase() + "%");
        };
    }

    public static Specification<Usuario> possuiOrigem(
            String origem) {

        return (root, query, criteriaBuilder) -> {

            if (origem == null || origem.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    criteriaBuilder.upper(
                            root.get("tipoUsuario").get("origem")),
                    origem.trim().toUpperCase());
        };
    }

    public static Specification<Usuario> possuiStatus(
            Boolean ativo) {

        return (root, query, criteriaBuilder) -> {

            if (ativo == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get("ativo"),
                    ativo);
        };
    }
}