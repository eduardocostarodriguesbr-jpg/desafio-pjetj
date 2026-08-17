package br.com.desafio.pjerj.usuarios.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.desafio.pjerj.usuarios.dto.UsuarioRequest;
import br.com.desafio.pjerj.usuarios.dto.UsuarioResponse;
import br.com.desafio.pjerj.usuarios.entity.TipoUsuario;
import br.com.desafio.pjerj.usuarios.entity.Usuario;
import br.com.desafio.pjerj.usuarios.exception.EmailUsuarioJaCadastradoException;
import br.com.desafio.pjerj.usuarios.exception.MatriculaUsuarioJaCadastradaException;
import br.com.desafio.pjerj.usuarios.exception.OrigemUsuarioInvalidaException;
import br.com.desafio.pjerj.usuarios.exception.UsuarioNaoEncontradoException;
import br.com.desafio.pjerj.usuarios.repository.TipoUsuarioRepository;
import br.com.desafio.pjerj.usuarios.repository.UsuarioRepository;
import br.com.desafio.pjerj.usuarios.specification.UsuarioSpecification;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final TipoUsuarioRepository tipoUsuarioRepository;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            TipoUsuarioRepository tipoUsuarioRepository) {

        this.usuarioRepository = usuarioRepository;
        this.tipoUsuarioRepository = tipoUsuarioRepository;
    }

    @Transactional
    public UsuarioResponse cadastrar(
            UsuarioRequest request) {

        validarEmailDisponivelParaCadastro(
                request.getEmail());

        validarMatriculaDisponivelParaCadastro(
                request.getMatricula());

        TipoUsuario tipoUsuario =
                buscarTipoUsuarioPorOrigem(
                        request.getOrigem());

        Usuario usuario = new Usuario();

        usuario.setNome(request.getNome());
        usuario.setMatricula(request.getMatricula());
        usuario.setDataNascimento(
                request.getDataNascimento());
        usuario.setEmail(request.getEmail());
        usuario.setTipoUsuario(tipoUsuario);

        Usuario usuarioSalvo =
                usuarioRepository.save(usuario);

        return toResponse(usuarioSalvo);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(
            Long id) {

        Usuario usuario =
                buscarUsuarioPorId(id);

        return toResponse(usuario);
    }

    @Transactional
    public UsuarioResponse atualizar(
            Long id,
            UsuarioRequest request) {

        Usuario usuario =
                buscarUsuarioPorId(id);

        validarEmailDisponivelParaEdicao(
                request.getEmail(),
                id);

        validarMatriculaDisponivelParaEdicao(
                request.getMatricula(),
                id);

        TipoUsuario tipoUsuario =
                buscarTipoUsuarioPorOrigem(
                        request.getOrigem());

        usuario.setNome(request.getNome());
        usuario.setMatricula(request.getMatricula());
        usuario.setDataNascimento(
                request.getDataNascimento());
        usuario.setEmail(request.getEmail());
        usuario.setTipoUsuario(tipoUsuario);

        Usuario usuarioAtualizado =
                usuarioRepository.save(usuario);

        return toResponse(usuarioAtualizado);
    }

    @Transactional
    public UsuarioResponse alterarStatus(
            Long id,
            Boolean ativo) {

        Usuario usuario =
                buscarUsuarioPorId(id);

        usuario.setAtivo(ativo);

        Usuario usuarioAtualizado =
                usuarioRepository.save(usuario);

        return toResponse(usuarioAtualizado);
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> pesquisar(
            String nome,
            String matricula,
            String email,
            String origem,
            Boolean ativo,
            Pageable pageable) {

        Specification<Usuario> specification =
                Specification
                        .where(
                                UsuarioSpecification
                                        .nomeContem(nome))
                        .and(
                                UsuarioSpecification
                                        .matriculaContem(matricula))
                        .and(
                                UsuarioSpecification
                                        .emailContem(email))
                        .and(
                                UsuarioSpecification
                                        .possuiOrigem(origem))
                        .and(
                                UsuarioSpecification
                                        .possuiStatus(ativo));

        return usuarioRepository
                .findAll(specification, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> buscarPorOrigem(
            String origem) {

        return usuarioRepository
                .buscarUsuariosPorOrigem(origem);
    }

    private void validarEmailDisponivelParaCadastro(
            String email) {

        boolean emailJaExiste =
                usuarioRepository
                        .existsByEmailIgnoreCase(email);

        if (emailJaExiste) {
            throw new EmailUsuarioJaCadastradoException(
                    email);
        }
    }

    private void validarEmailDisponivelParaEdicao(
            String email,
            Long id) {

        boolean emailJaExiste =
                usuarioRepository
                        .existsByEmailIgnoreCaseAndIdNot(
                                email,
                                id);

        if (emailJaExiste) {
            throw new EmailUsuarioJaCadastradoException(
                    email);
        }
    }

    private void validarMatriculaDisponivelParaCadastro(
            String matricula) {

        if (
                matricula == null ||
                matricula.isBlank()
        ) {
            return;
        }

        boolean matriculaJaExiste =
                usuarioRepository
                        .existsByMatricula(
                                matricula);

        if (matriculaJaExiste) {
            throw new MatriculaUsuarioJaCadastradaException(
                    matricula);
        }
    }

    private void validarMatriculaDisponivelParaEdicao(
            String matricula,
            Long id) {

        if (
                matricula == null ||
                matricula.isBlank()
        ) {
            return;
        }

        boolean matriculaJaExiste =
                usuarioRepository
                        .existsByMatriculaAndIdNot(
                                matricula,
                                id);

        if (matriculaJaExiste) {
            throw new MatriculaUsuarioJaCadastradaException(
                    matricula);
        }
    }

    private Usuario buscarUsuarioPorId(
            Long id) {

        return usuarioRepository
                .findById(id)
                .orElseThrow(() ->
                        new UsuarioNaoEncontradoException(id));
    }

    private TipoUsuario buscarTipoUsuarioPorOrigem(
            String origem) {

        return tipoUsuarioRepository
                .findByOrigem(origem)
                .orElseThrow(() ->
                        new OrigemUsuarioInvalidaException(
                                origem));
    }

    private UsuarioResponse toResponse(
            Usuario usuario) {

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getMatricula(),
                usuario.getDataNascimento(),
                usuario.getEmail(),
                usuario.getTipoUsuario().getOrigem(),
                usuario.getTipoUsuario().getDescricao(),
                usuario.getAtivo(),
                usuario.getCriadoEm(),
                usuario.getAtualizadoEm());
    }
}