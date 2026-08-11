package br.com.desafio.pjerj.usuarios.service;

import org.springframework.stereotype.Service;

import br.com.desafio.pjerj.usuarios.dto.UsuarioRequest;
import br.com.desafio.pjerj.usuarios.dto.UsuarioResponse;
import br.com.desafio.pjerj.usuarios.entity.TipoUsuario;
import br.com.desafio.pjerj.usuarios.entity.Usuario;
import br.com.desafio.pjerj.usuarios.repository.TipoUsuarioRepository;
import br.com.desafio.pjerj.usuarios.repository.UsuarioRepository;
import br.com.desafio.pjerj.usuarios.exception.UsuarioNaoEncontradoException;

import java.util.List;

import br.com.desafio.pjerj.usuarios.repository.projection.UsuarioOrigemProjection;
import org.springframework.transaction.annotation.Transactional;
import br.com.desafio.pjerj.usuarios.exception.OrigemUsuarioInvalidaException;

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

    public UsuarioResponse cadastrar(UsuarioRequest request) {

        TipoUsuario tipoUsuario = tipoUsuarioRepository
                .findByOrigem(request.getOrigem())
                .orElseThrow(() ->
                        new OrigemUsuarioInvalidaException(request.getOrigem()));

        Usuario usuario = new Usuario();

        usuario.setNome(request.getNome());
        usuario.setMatricula(request.getMatricula());
        usuario.setDataNascimento(request.getDataNascimento());
        usuario.setEmail(request.getEmail());
        usuario.setTipoUsuario(tipoUsuario);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        return toResponse(usuarioSalvo);
    }

    public UsuarioResponse buscarPorId(Long id) {

        Usuario usuario = usuarioRepository
                .findById(id)
                .orElseThrow(() ->
                    new UsuarioNaoEncontradoException(id));

        return toResponse(usuario);
    }

    @Transactional
    public List<UsuarioResponse> buscarPorOrigem(String origem) {

        List<UsuarioOrigemProjection> usuarios =
                usuarioRepository.buscarUsuariosPorOrigem(origem);

        return usuarios.stream()
                .map(usuario -> new UsuarioResponse(
                        usuario.getId(),
                        usuario.getNome(),
                        usuario.getMatricula(),
                        usuario.getDataNascimento(),
                        usuario.getEmail(),
                        usuario.getOrigem(),
                        usuario.getTipoUsuario()))
                .toList();
    }

    private UsuarioResponse toResponse(Usuario usuario) {

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getMatricula(),
                usuario.getDataNascimento(),
                usuario.getEmail(),
                usuario.getTipoUsuario().getOrigem(),
                usuario.getTipoUsuario().getDescricao());
    }
}