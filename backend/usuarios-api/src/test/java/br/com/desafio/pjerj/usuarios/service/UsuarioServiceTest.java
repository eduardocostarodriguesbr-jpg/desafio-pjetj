package br.com.desafio.pjerj.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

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
    @DisplayName("Deve cadastrar usuário quando os dados forem válidos")
    void deveCadastrarUsuarioComDadosValidos() {

        UsuarioRequest request =
                criarRequestPadrao();

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuarioSalvo =
                criarUsuario(
                        request,
                        tipoUsuario,
                        true);

        when(usuarioRepository
                .existsByEmailIgnoreCase(
                        request.getEmail()))
                .thenReturn(false);

        when(usuarioRepository
                .existsByMatricula(
                        request.getMatricula()))
                .thenReturn(false);

        when(tipoUsuarioRepository
                .findByOrigem(
                        request.getOrigem()))
                .thenReturn(
                        Optional.of(tipoUsuario));

        when(usuarioRepository
                .save(any(Usuario.class)))
                .thenReturn(usuarioSalvo);

        UsuarioResponse response =
                usuarioService.cadastrar(request);

        assertNotNull(response);

        assertEquals(
                "Usuario Teste",
                response.getNome());

        assertEquals(
                "123456",
                response.getMatricula());

        assertEquals(
                LocalDate.of(1990, 1, 10),
                response.getDataNascimento());

        assertEquals(
                "usuario@teste.com",
                response.getEmail());

        assertEquals(
                "E",
                response.getOrigem());

        assertEquals(
                "Externo",
                response.getTipoUsuario());

        assertTrue(
                response.getAtivo());

        verify(usuarioRepository)
                .existsByEmailIgnoreCase(
                        request.getEmail());

        verify(usuarioRepository)
                .existsByMatricula(
                        request.getMatricula());

        verify(tipoUsuarioRepository)
                .findByOrigem("E");

        verify(usuarioRepository)
                .save(any(Usuario.class));
    }

    @Test
    @DisplayName("Não deve cadastrar usuário quando o e-mail já estiver cadastrado")
    void naoDeveCadastrarQuandoEmailJaExistir() {

        UsuarioRequest request =
                criarRequestPadrao();

        when(usuarioRepository
                .existsByEmailIgnoreCase(
                        request.getEmail()))
                .thenReturn(true);

        assertThrows(
                EmailUsuarioJaCadastradoException.class,
                () ->
                        usuarioService
                                .cadastrar(request));

        verify(usuarioRepository)
                .existsByEmailIgnoreCase(
                        request.getEmail());

        verify(usuarioRepository, never())
                .existsByMatricula(
                        anyString());

        verify(tipoUsuarioRepository, never())
                .findByOrigem(
                        anyString());

        verify(usuarioRepository, never())
                .save(
                        any(Usuario.class));
    }

    @Test
    @DisplayName("Não deve cadastrar usuário quando a matrícula já estiver cadastrada")
    void naoDeveCadastrarQuandoMatriculaJaExistir() {

        UsuarioRequest request =
                criarRequestPadrao();

        when(usuarioRepository
                .existsByEmailIgnoreCase(
                        request.getEmail()))
                .thenReturn(false);

        when(usuarioRepository
                .existsByMatricula(
                        request.getMatricula()))
                .thenReturn(true);

        assertThrows(
                MatriculaUsuarioJaCadastradaException.class,
                () ->
                        usuarioService
                                .cadastrar(request));

        verify(usuarioRepository)
                .existsByEmailIgnoreCase(
                        request.getEmail());

        verify(usuarioRepository)
                .existsByMatricula(
                        request.getMatricula());

        verify(tipoUsuarioRepository, never())
                .findByOrigem(
                        anyString());

        verify(usuarioRepository, never())
                .save(
                        any(Usuario.class));
    }

    @Test
    @DisplayName("Deve permitir cadastro sem matrícula")
    void devePermitirCadastroSemMatricula() {

        UsuarioRequest request =
                criarRequestPadrao();

        request.setMatricula(null);

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuarioSalvo =
                criarUsuario(
                        request,
                        tipoUsuario,
                        true);

        when(usuarioRepository
                .existsByEmailIgnoreCase(
                        request.getEmail()))
                .thenReturn(false);

        when(tipoUsuarioRepository
                .findByOrigem("E"))
                .thenReturn(
                        Optional.of(tipoUsuario));

        when(usuarioRepository
                .save(any(Usuario.class)))
                .thenReturn(usuarioSalvo);

        UsuarioResponse response =
                usuarioService.cadastrar(request);

        assertNotNull(response);
        assertNull(response.getMatricula());

        verify(usuarioRepository, never())
                .existsByMatricula(
                        anyString());

        verify(usuarioRepository)
                .save(
                        any(Usuario.class));
    }

    @Test
    @DisplayName("Não deve cadastrar usuário quando a origem for inválida")
    void deveLancarExcecaoQuandoOrigemNaoExistir() {

        UsuarioRequest request =
                criarRequestPadrao();

        request.setOrigem("Z");

        when(usuarioRepository
                .existsByEmailIgnoreCase(
                        request.getEmail()))
                .thenReturn(false);

        when(usuarioRepository
                .existsByMatricula(
                        request.getMatricula()))
                .thenReturn(false);

        when(tipoUsuarioRepository
                .findByOrigem("Z"))
                .thenReturn(
                        Optional.empty());

        assertThrows(
                OrigemUsuarioInvalidaException.class,
                () ->
                        usuarioService
                                .cadastrar(request));

        verify(tipoUsuarioRepository)
                .findByOrigem("Z");

        verify(usuarioRepository, never())
                .save(
                        any(Usuario.class));
    }

    @Test
    @DisplayName("Deve buscar usuário existente pelo ID")
    void deveBuscarUsuarioPorId() {

        UsuarioRequest request =
                criarRequestPadrao();

        request.setOrigem("F");

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "F",
                        "Funcionário");

        Usuario usuario =
                criarUsuario(
                        request,
                        tipoUsuario,
                        true);

        when(usuarioRepository
                .findById(1L))
                .thenReturn(
                        Optional.of(usuario));

        UsuarioResponse response =
                usuarioService.buscarPorId(1L);

        assertNotNull(response);

        assertEquals(
                "Usuario Teste",
                response.getNome());

        assertEquals(
                "123456",
                response.getMatricula());

        assertEquals(
                "usuario@teste.com",
                response.getEmail());

        assertEquals(
                "F",
                response.getOrigem());

        assertEquals(
                "Funcionário",
                response.getTipoUsuario());

        assertTrue(
                response.getAtivo());

        verify(usuarioRepository)
                .findById(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar usuário inexistente")
    void deveLancarExcecaoQuandoUsuarioNaoExistir() {

        when(usuarioRepository
                .findById(999L))
                .thenReturn(
                        Optional.empty());

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () ->
                        usuarioService
                                .buscarPorId(999L));

        verify(usuarioRepository)
                .findById(999L);
    }

    @Test
    @DisplayName("Deve atualizar usuário quando os dados forem válidos")
    void deveAtualizarUsuarioComDadosValidos() {

        Long id = 1L;

        UsuarioRequest dadosAtuais =
                criarRequestPadrao();

        TipoUsuario tipoAtual =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuarioExistente =
                criarUsuario(
                        dadosAtuais,
                        tipoAtual,
                        true);

        UsuarioRequest requestAtualizacao =
                criarRequestPadrao();

        requestAtualizacao.setNome(
                "Usuario Atualizado");

        requestAtualizacao.setMatricula(
                "654321");

        requestAtualizacao.setEmail(
                "atualizado@teste.com");

        requestAtualizacao.setOrigem(
                "F");

        TipoUsuario novoTipo =
                criarTipoUsuario(
                        "F",
                        "Funcionário");

        when(usuarioRepository
                .findById(id))
                .thenReturn(
                        Optional.of(usuarioExistente));

        when(usuarioRepository
                .existsByEmailIgnoreCaseAndIdNot(
                        requestAtualizacao.getEmail(),
                        id))
                .thenReturn(false);

        when(usuarioRepository
                .existsByMatriculaAndIdNot(
                        requestAtualizacao.getMatricula(),
                        id))
                .thenReturn(false);

        when(tipoUsuarioRepository
                .findByOrigem("F"))
                .thenReturn(
                        Optional.of(novoTipo));

        when(usuarioRepository
                .save(usuarioExistente))
                .thenReturn(usuarioExistente);

        UsuarioResponse response =
                usuarioService.atualizar(
                        id,
                        requestAtualizacao);

        assertNotNull(response);

        assertEquals(
                "Usuario Atualizado",
                response.getNome());

        assertEquals(
                "654321",
                response.getMatricula());

        assertEquals(
                "atualizado@teste.com",
                response.getEmail());

        assertEquals(
                "F",
                response.getOrigem());

        assertEquals(
                "Funcionário",
                response.getTipoUsuario());

        verify(usuarioRepository)
                .existsByEmailIgnoreCaseAndIdNot(
                        requestAtualizacao.getEmail(),
                        id);

        verify(usuarioRepository)
                .existsByMatriculaAndIdNot(
                        requestAtualizacao.getMatricula(),
                        id);

        verify(usuarioRepository)
                .save(usuarioExistente);
    }

    @Test
    @DisplayName("Deve permitir manter o próprio e-mail durante a edição")
    void devePermitirManterProprioEmailNaEdicao() {

        Long id = 1L;

        UsuarioRequest request =
                criarRequestPadrao();

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuario =
                criarUsuario(
                        request,
                        tipoUsuario,
                        true);

        when(usuarioRepository
                .findById(id))
                .thenReturn(
                        Optional.of(usuario));

        when(usuarioRepository
                .existsByEmailIgnoreCaseAndIdNot(
                        request.getEmail(),
                        id))
                .thenReturn(false);

        when(usuarioRepository
                .existsByMatriculaAndIdNot(
                        request.getMatricula(),
                        id))
                .thenReturn(false);

        when(tipoUsuarioRepository
                .findByOrigem("E"))
                .thenReturn(
                        Optional.of(tipoUsuario));

        when(usuarioRepository
                .save(usuario))
                .thenReturn(usuario);

        UsuarioResponse response =
                usuarioService.atualizar(
                        id,
                        request);

        assertNotNull(response);

        assertEquals(
                "usuario@teste.com",
                response.getEmail());

        verify(usuarioRepository)
                .existsByEmailIgnoreCaseAndIdNot(
                        request.getEmail(),
                        id);

        verify(usuarioRepository)
                .save(usuario);
    }

    @Test
    @DisplayName("Deve permitir manter a própria matrícula durante a edição")
    void devePermitirManterPropriaMatriculaNaEdicao() {

        Long id = 1L;

        UsuarioRequest request =
                criarRequestPadrao();

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuario =
                criarUsuario(
                        request,
                        tipoUsuario,
                        true);

        when(usuarioRepository
                .findById(id))
                .thenReturn(
                        Optional.of(usuario));

        when(usuarioRepository
                .existsByEmailIgnoreCaseAndIdNot(
                        request.getEmail(),
                        id))
                .thenReturn(false);

        when(usuarioRepository
                .existsByMatriculaAndIdNot(
                        request.getMatricula(),
                        id))
                .thenReturn(false);

        when(tipoUsuarioRepository
                .findByOrigem("E"))
                .thenReturn(
                        Optional.of(tipoUsuario));

        when(usuarioRepository
                .save(usuario))
                .thenReturn(usuario);

        UsuarioResponse response =
                usuarioService.atualizar(
                        id,
                        request);

        assertNotNull(response);

        assertEquals(
                "123456",
                response.getMatricula());

        verify(usuarioRepository)
                .existsByMatriculaAndIdNot(
                        request.getMatricula(),
                        id);

        verify(usuarioRepository)
                .save(usuario);
    }

    @Test
    @DisplayName("Não deve atualizar usuário com e-mail pertencente a outro usuário")
    void naoDeveAtualizarComEmailDeOutroUsuario() {

        Long id = 1L;

        UsuarioRequest request =
                criarRequestPadrao();

        request.setEmail(
                "existente@teste.com");

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuario =
                criarUsuario(
                        criarRequestPadrao(),
                        tipoUsuario,
                        true);

        when(usuarioRepository
                .findById(id))
                .thenReturn(
                        Optional.of(usuario));

        when(usuarioRepository
                .existsByEmailIgnoreCaseAndIdNot(
                        request.getEmail(),
                        id))
                .thenReturn(true);

        assertThrows(
                EmailUsuarioJaCadastradoException.class,
                () ->
                        usuarioService
                                .atualizar(
                                        id,
                                        request));

        verify(usuarioRepository, never())
                .save(
                        any(Usuario.class));
    }

    @Test
    @DisplayName("Não deve atualizar usuário com matrícula pertencente a outro usuário")
    void naoDeveAtualizarComMatriculaDeOutroUsuario() {

        Long id = 1L;

        UsuarioRequest request =
                criarRequestPadrao();

        request.setMatricula(
                "999999");

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuario =
                criarUsuario(
                        criarRequestPadrao(),
                        tipoUsuario,
                        true);

        when(usuarioRepository
                .findById(id))
                .thenReturn(
                        Optional.of(usuario));

        when(usuarioRepository
                .existsByEmailIgnoreCaseAndIdNot(
                        request.getEmail(),
                        id))
                .thenReturn(false);

        when(usuarioRepository
                .existsByMatriculaAndIdNot(
                        request.getMatricula(),
                        id))
                .thenReturn(true);

        assertThrows(
                MatriculaUsuarioJaCadastradaException.class,
                () ->
                        usuarioService
                                .atualizar(
                                        id,
                                        request));

        verify(usuarioRepository, never())
                .save(
                        any(Usuario.class));
    }

    @Test
    @DisplayName("Deve permitir remover matrícula durante a edição")
    void devePermitirRemoverMatriculaNaEdicao() {

        Long id = 1L;

        UsuarioRequest request =
                criarRequestPadrao();

        request.setMatricula(null);

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuario =
                criarUsuario(
                        criarRequestPadrao(),
                        tipoUsuario,
                        true);

        when(usuarioRepository
                .findById(id))
                .thenReturn(
                        Optional.of(usuario));

        when(usuarioRepository
                .existsByEmailIgnoreCaseAndIdNot(
                        request.getEmail(),
                        id))
                .thenReturn(false);

        when(tipoUsuarioRepository
                .findByOrigem("E"))
                .thenReturn(
                        Optional.of(tipoUsuario));

        when(usuarioRepository
                .save(usuario))
                .thenReturn(usuario);

        UsuarioResponse response =
                usuarioService.atualizar(
                        id,
                        request);

        assertNotNull(response);
        assertNull(response.getMatricula());

        verify(usuarioRepository, never())
                .existsByMatriculaAndIdNot(
                        anyString(),
                        any(Long.class));

        verify(usuarioRepository)
                .save(usuario);
    }

    @Test
    @DisplayName("Deve inativar usuário")
    void deveInativarUsuario() {

        Long id = 1L;

        UsuarioRequest request =
                criarRequestPadrao();

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuario =
                criarUsuario(
                        request,
                        tipoUsuario,
                        true);

        when(usuarioRepository
                .findById(id))
                .thenReturn(
                        Optional.of(usuario));

        when(usuarioRepository
                .save(usuario))
                .thenReturn(usuario);

        UsuarioResponse response =
                usuarioService.alterarStatus(
                        id,
                        false);

        assertNotNull(response);

        assertFalse(
                response.getAtivo());

        assertFalse(
                usuario.getAtivo());

        verify(usuarioRepository)
                .findById(id);

        verify(usuarioRepository)
                .save(usuario);
    }

    @Test
    @DisplayName("Deve ativar usuário")
    void deveAtivarUsuario() {

        Long id = 1L;

        UsuarioRequest request =
                criarRequestPadrao();

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuario =
                criarUsuario(
                        request,
                        tipoUsuario,
                        false);

        when(usuarioRepository
                .findById(id))
                .thenReturn(
                        Optional.of(usuario));

        when(usuarioRepository
                .save(usuario))
                .thenReturn(usuario);

        UsuarioResponse response =
                usuarioService.alterarStatus(
                        id,
                        true);

        assertNotNull(response);

        assertTrue(
                response.getAtivo());

        assertTrue(
                usuario.getAtivo());

        verify(usuarioRepository)
                .findById(id);

        verify(usuarioRepository)
                .save(usuario);
    }

    @Test
    @DisplayName("Deve lançar exceção ao alterar status de usuário inexistente")
    void deveLancarExcecaoAoAlterarStatusDeUsuarioInexistente() {

        when(usuarioRepository
                .findById(999L))
                .thenReturn(
                        Optional.empty());

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () ->
                        usuarioService
                                .alterarStatus(
                                        999L,
                                        false));

        verify(usuarioRepository, never())
                .save(
                        any(Usuario.class));
    }

    @Test
    @DisplayName("Deve pesquisar usuários com paginação")
    void devePesquisarUsuariosComPaginacao() {

        UsuarioRequest request =
                criarRequestPadrao();

        TipoUsuario tipoUsuario =
                criarTipoUsuario(
                        "E",
                        "Externo");

        Usuario usuario =
                criarUsuario(
                        request,
                        tipoUsuario,
                        true);

        Pageable pageable =
                PageRequest.of(
                        0,
                        10);

        Page<Usuario> pagina =
                new PageImpl<>(
                        List.of(usuario),
                        pageable,
                        1);

        when(usuarioRepository
                .findAll(
                        any(Specification.class),
                        any(Pageable.class)))
                .thenReturn(pagina);

        Page<UsuarioResponse> resultado =
                usuarioService.pesquisar(
                        "Usuario",
                        "123",
                        "@teste.com",
                        "E",
                        true,
                        pageable);

        assertNotNull(resultado);

        assertEquals(
                1,
                resultado.getTotalElements());

        assertEquals(
                1,
                resultado.getContent().size());

        UsuarioResponse response =
                resultado
                        .getContent()
                        .get(0);

        assertEquals(
                "Usuario Teste",
                response.getNome());

        assertEquals(
                "usuario@teste.com",
                response.getEmail());

        assertEquals(
                "E",
                response.getOrigem());

        assertTrue(
                response.getAtivo());

        verify(usuarioRepository)
                .findAll(
                        any(Specification.class),
                        any(Pageable.class));
    }

    @Test
    @DisplayName("Deve buscar usuários por origem")
    void deveBuscarUsuariosPorOrigem() {

        UsuarioResponse response =
                new UsuarioResponse(
                        1L,
                        "Usuario Teste",
                        "123456",
                        LocalDate.of(
                                1990,
                                1,
                                10),
                        "usuario@teste.com",
                        "E",
                        "Externo",
                        true,
                        LocalDateTime.now(),
                        LocalDateTime.now());

        when(usuarioRepository
                .buscarUsuariosPorOrigem("E"))
                .thenReturn(
                        List.of(response));

        List<UsuarioResponse> resultado =
                usuarioService
                        .buscarPorOrigem("E");

        assertNotNull(resultado);

        assertEquals(
                1,
                resultado.size());

        assertEquals(
                "Usuario Teste",
                resultado
                        .get(0)
                        .getNome());

        assertEquals(
                "E",
                resultado
                        .get(0)
                        .getOrigem());

        verify(usuarioRepository)
                .buscarUsuariosPorOrigem("E");
    }

    private UsuarioRequest criarRequestPadrao() {

        UsuarioRequest request =
                new UsuarioRequest();

        request.setNome(
                "Usuario Teste");

        request.setMatricula(
                "123456");

        request.setDataNascimento(
                LocalDate.of(
                        1990,
                        1,
                        10));

        request.setEmail(
                "usuario@teste.com");

        request.setOrigem(
                "E");

        return request;
    }

    private TipoUsuario criarTipoUsuario(
            String origem,
            String descricao) {

        TipoUsuario tipoUsuario =
                new TipoUsuario();

        tipoUsuario.setOrigem(
                origem);

        tipoUsuario.setDescricao(
                descricao);

        return tipoUsuario;
    }

    private Usuario criarUsuario(
            UsuarioRequest request,
            TipoUsuario tipoUsuario,
            Boolean ativo) {

        Usuario usuario =
                new Usuario();

        usuario.setNome(
                request.getNome());

        usuario.setMatricula(
                request.getMatricula());

        usuario.setDataNascimento(
                request.getDataNascimento());

        usuario.setEmail(
                request.getEmail());

        usuario.setTipoUsuario(
                tipoUsuario);

        usuario.setAtivo(
                ativo);

        return usuario;
    }
}