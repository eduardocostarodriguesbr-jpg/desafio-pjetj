package br.com.desafio.pjerj.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.desafio.pjerj.usuarios.dto.TipoUsuarioResponse;
import br.com.desafio.pjerj.usuarios.entity.TipoUsuario;
import br.com.desafio.pjerj.usuarios.repository.TipoUsuarioRepository;

import static org.mockito.Mockito.mock;

@DisplayName("Testes do serviço de tipos de usuários por cache")
class TipoUsuarioServiceCacheTest {

    private TipoUsuarioRepository repository;
    private TipoUsuarioService service;
    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {

        context = new AnnotationConfigApplicationContext(TestConfig.class);

        repository = context.getBean(TipoUsuarioRepository.class);
        service = context.getBean(TipoUsuarioService.class);

        TipoUsuario tipo = new TipoUsuario();
        tipo.setOrigem("E");
        tipo.setDescricao("Externo");

        when(repository.findAll())
                .thenReturn(List.of(tipo));
    }

    @Test
    void deveConsultarRepositorioApenasUmaVezQuandoResultadoEstiverEmCache() {

        List<TipoUsuarioResponse> primeiraConsulta =
                service.listarTodos();

        List<TipoUsuarioResponse> segundaConsulta =
                service.listarTodos();

        assertEquals(1, primeiraConsulta.size());
        assertEquals(1, segundaConsulta.size());

        verify(repository, times(1)).findAll();
    }

    @Configuration
    @EnableCaching
    static class TestConfig {

        @Bean
        TipoUsuarioRepository tipoUsuarioRepository() {
            return mock(TipoUsuarioRepository.class);
        }

        @Bean
        TipoUsuarioService tipoUsuarioService(
                TipoUsuarioRepository repository) {

            return new TipoUsuarioService(repository);
        }

        @Bean
        CacheManager cacheManager() {
            return new org.springframework.cache.concurrent
                    .ConcurrentMapCacheManager("tiposUsuario");
        }
    }
}