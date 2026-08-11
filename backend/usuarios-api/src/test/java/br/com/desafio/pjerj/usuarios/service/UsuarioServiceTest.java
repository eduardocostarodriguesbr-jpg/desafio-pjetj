package br.com.desafio.pjerj.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.desafio.pjerj.usuarios.dto.UsuarioRequest;
import br.com.desafio.pjerj.usuarios.dto.UsuarioResponse;
import br.com.desafio.pjerj.usuarios.entity.TipoUsuario;
import br.com.desafio.pjerj.usuarios.entity.Usuario;
import br.com.desafio.pjerj.usuarios.repository.TipoUsuarioRepository;
import br.com.desafio.pjerj.usuarios.repository.UsuarioRepository;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;

import org.junit.jupiter.api.DisplayName;

import br.com.desafio.pjerj.usuarios.exception.OrigemUsuarioInvalidaException;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do serviço de usuários")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private TipoUsuarioRepository tipoUsuarioRepository;

    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioService = new UsuarioService(
                usuarioRepository,
                tipoUsuarioRepository);
    }

    @Test
    @DisplayName("Deve cadastrar usuário quando a origem for válida")
    void deveCadastrarUsuarioComOrigemValida() {

        UsuarioRequest request = new UsuarioRequest();
        request.setNome("Usuario Teste");
        request.setMatricula("123456");
        request.setDataNascimento(LocalDate.of(1990, 1, 10));
        request.setEmail("usuario@teste.com");
        request.setOrigem("E");

        TipoUsuario tipoUsuario = new TipoUsuario();
        tipoUsuario.setOrigem("E");
        tipoUsuario.setDescricao("Externo");

        Usuario usuarioSalvo = new Usuario();
        usuarioSalvo.setNome(request.getNome());
        usuarioSalvo.setMatricula(request.getMatricula());
        usuarioSalvo.setDataNascimento(request.getDataNascimento());
        usuarioSalvo.setEmail(request.getEmail());
        usuarioSalvo.setTipoUsuario(tipoUsuario);

        when(tipoUsuarioRepository.findByOrigem("E"))
                .thenReturn(Optional.of(tipoUsuario));

        when(usuarioRepository.save(any(Usuario.class)))
                .thenReturn(usuarioSalvo);

        UsuarioResponse response = usuarioService.cadastrar(request);

        assertNotNull(response);
        assertEquals("Usuario Teste", response.getNome());
        assertEquals("E", response.getOrigem());
        assertEquals("Externo", response.getTipoUsuario());

        verify(tipoUsuarioRepository).findByOrigem("E");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Não deve cadastrar usuário quando a origem for inválida")
    void deveLancarExcecaoQuandoOrigemNaoExistir() {

        UsuarioRequest request = new UsuarioRequest();
        request.setNome("Usuario Teste");
        request.setMatricula("123456");
        request.setDataNascimento(LocalDate.of(1990, 1, 10));
        request.setEmail("usuario@teste.com");
        request.setOrigem("Z");

        when(tipoUsuarioRepository.findByOrigem("Z"))
                .thenReturn(Optional.empty());

        assertThrows(
                OrigemUsuarioInvalidaException.class,
                () -> usuarioService.cadastrar(request));

        verify(tipoUsuarioRepository).findByOrigem("Z");

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve buscar usuário existente pelo ID")
    void deveBuscarUsuarioPorId() {

        TipoUsuario tipoUsuario = new TipoUsuario();
        tipoUsuario.setOrigem("F");
        tipoUsuario.setDescricao("Funcionário");

        Usuario usuario = new Usuario();
        usuario.setNome("Usuario Teste");
        usuario.setMatricula("123456");
        usuario.setDataNascimento(LocalDate.of(1990, 1, 10));
        usuario.setEmail("usuario@teste.com");
        usuario.setTipoUsuario(tipoUsuario);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        UsuarioResponse response = usuarioService.buscarPorId(1L);

        assertNotNull(response);
        assertEquals("Usuario Teste", response.getNome());
        assertEquals("123456", response.getMatricula());
        assertEquals("usuario@teste.com", response.getEmail());
        assertEquals("F", response.getOrigem());
        assertEquals("Funcionário", response.getTipoUsuario());

        verify(usuarioRepository).findById(1L);
    }
}