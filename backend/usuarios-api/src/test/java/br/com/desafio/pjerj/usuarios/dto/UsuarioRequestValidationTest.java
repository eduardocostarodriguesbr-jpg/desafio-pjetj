package br.com.desafio.pjerj.usuarios.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

@DisplayName("Validações dos dados de usuário")
class UsuarioRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {

        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Deve aceitar usuário com todos os dados válidos")
    void deveAceitarUsuarioValido() {

        UsuarioRequest request =
                criarRequestValido();

        Set<ConstraintViolation<UsuarioRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Deve rejeitar nome vazio")
    void deveRejeitarNomeVazio() {

        UsuarioRequest request =
                criarRequestValido();

        request.setNome("");

        validarMensagem(
                request,
                "nome",
                "Informe o nome do usuário.");
    }

    @Test
    @DisplayName("Deve rejeitar nome contendo apenas espaços")
    void deveRejeitarNomeComApenasEspacos() {

        UsuarioRequest request =
                criarRequestValido();

        request.setNome("   ");

        validarMensagem(
                request,
                "nome",
                "Informe o nome do usuário.");
    }

    @Test
    @DisplayName("Deve rejeitar nome maior que 150 caracteres")
    void deveRejeitarNomeMaiorQueLimite() {

        UsuarioRequest request =
                criarRequestValido();

        request.setNome(
                "A".repeat(151));

        validarMensagem(
                request,
                "nome",
                "O nome deve possuir no máximo 150 caracteres.");
    }

    @Test
    @DisplayName("Deve aceitar nome com exatamente 150 caracteres")
    void deveAceitarNomeNoLimite() {

        UsuarioRequest request =
                criarRequestValido();

        request.setNome(
                "A".repeat(150));

        Set<ConstraintViolation<UsuarioRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Deve permitir matrícula nula")
    void devePermitirMatriculaNula() {

        UsuarioRequest request =
                criarRequestValido();

        request.setMatricula(null);

        Set<ConstraintViolation<UsuarioRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Deve rejeitar matrícula maior que 30 caracteres")
    void deveRejeitarMatriculaMaiorQueLimite() {

        UsuarioRequest request =
                criarRequestValido();

        request.setMatricula(
                "1".repeat(31));

        validarMensagem(
                request,
                "matricula",
                "A matrícula deve possuir no máximo 30 caracteres.");
    }

    @Test
    @DisplayName("Deve aceitar matrícula com exatamente 30 caracteres")
    void deveAceitarMatriculaNoLimite() {

        UsuarioRequest request =
                criarRequestValido();

        request.setMatricula(
                "1".repeat(30));

        Set<ConstraintViolation<UsuarioRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Deve rejeitar data de nascimento nula")
    void deveRejeitarDataNascimentoNula() {

        UsuarioRequest request =
                criarRequestValido();

        request.setDataNascimento(null);

        validarMensagem(
                request,
                "dataNascimento",
                "Informe a data de nascimento.");
    }

    @Test
    @DisplayName("Deve rejeitar data de nascimento atual")
    void deveRejeitarDataNascimentoAtual() {

        UsuarioRequest request =
                criarRequestValido();

        request.setDataNascimento(
                LocalDate.now());

        validarMensagem(
                request,
                "dataNascimento",
                "A data de nascimento deve ser anterior à data atual.");
    }

    @Test
    @DisplayName("Deve rejeitar data de nascimento futura")
    void deveRejeitarDataNascimentoFutura() {

        UsuarioRequest request =
                criarRequestValido();

        request.setDataNascimento(
                LocalDate.now().plusDays(1));

        validarMensagem(
                request,
                "dataNascimento",
                "A data de nascimento deve ser anterior à data atual.");
    }

    @Test
    @DisplayName("Deve aceitar data de nascimento anterior à data atual")
    void deveAceitarDataNascimentoPassada() {

        UsuarioRequest request =
                criarRequestValido();

        request.setDataNascimento(
                LocalDate.now().minusDays(1));

        Set<ConstraintViolation<UsuarioRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Deve rejeitar e-mail vazio")
    void deveRejeitarEmailVazio() {

        UsuarioRequest request =
                criarRequestValido();

        request.setEmail("");

        validarMensagem(
                request,
                "email",
                "Informe o e-mail do usuário.");
    }

    @Test
    @DisplayName("Deve rejeitar e-mail em formato inválido")
    void deveRejeitarEmailInvalido() {

        UsuarioRequest request =
                criarRequestValido();

        request.setEmail(
                "email-invalido");

        validarMensagem(
                request,
                "email",
                "Informe um endereço de e-mail válido.");
    }

    @Test
    @DisplayName("Deve rejeitar e-mail maior que 150 caracteres")
    void deveRejeitarEmailMaiorQueLimite() {

        UsuarioRequest request =
                criarRequestValido();

        String dominio =
                "@teste.com";

        request.setEmail(
                "a".repeat(
                        151 - dominio.length())
                        + dominio);

        validarMensagem(
                request,
                "email",
                "O e-mail deve possuir no máximo 150 caracteres.");
    }

    @Test
    @DisplayName("Deve rejeitar origem vazia")
    void deveRejeitarOrigemVazia() {

        UsuarioRequest request =
                criarRequestValido();

        request.setOrigem("");

        validarMensagem(
                request,
                "origem",
                "Informe o tipo de usuário.");
    }

    @Test
    @DisplayName("Deve rejeitar origem com mais de um caractere")
    void deveRejeitarOrigemMaiorQueUmCaractere() {

        UsuarioRequest request =
                criarRequestValido();

        request.setOrigem("EX");

        validarMensagem(
                request,
                "origem",
                "O código do tipo de usuário deve possuir 1 caractere.");
    }

    @Test
    @DisplayName("Deve aceitar origem com exatamente um caractere")
    void deveAceitarOrigemComUmCaractere() {

        UsuarioRequest request =
                criarRequestValido();

        request.setOrigem("E");

        Set<ConstraintViolation<UsuarioRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    private UsuarioRequest criarRequestValido() {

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

    private void validarMensagem(
            UsuarioRequest request,
            String campo,
            String mensagemEsperada) {

        Set<ConstraintViolation<UsuarioRequest>> violations =
                validator.validate(request);

        boolean encontrouViolacao =
                violations.stream()
                        .anyMatch(violation ->
                                violation
                                        .getPropertyPath()
                                        .toString()
                                        .equals(campo)
                                &&
                                violation
                                        .getMessage()
                                        .equals(
                                                mensagemEsperada));

        assertTrue(
                encontrouViolacao,
                () ->
                        "Era esperada a validação do campo '"
                                + campo
                                + "' com a mensagem '"
                                + mensagemEsperada
                                + "', mas foram encontradas: "
                                + violations);

        assertEquals(
                1,
                violations.stream()
                        .filter(violation ->
                                violation
                                        .getPropertyPath()
                                        .toString()
                                        .equals(campo)
                                &&
                                violation
                                        .getMessage()
                                        .equals(
                                                mensagemEsperada))
                        .count());
    }
}