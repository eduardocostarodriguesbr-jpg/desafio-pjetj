package br.com.desafio.pjerj.usuarios.repository;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;

import br.com.desafio.pjerj.usuarios.dto.UsuarioResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

@Repository
public class UsuarioRepositoryImpl
        implements UsuarioRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @SuppressWarnings("unchecked")
    public List<UsuarioResponse> buscarUsuariosPorOrigem(
            String origem) {

        StoredProcedureQuery procedure =
                entityManager.createStoredProcedureQuery(
                        "buscar_usuarios_por_origem");

        procedure.registerStoredProcedureParameter(
                "p_origem",
                String.class,
                ParameterMode.IN);

        procedure.registerStoredProcedureParameter(
                "p_resultado",
                void.class,
                ParameterMode.REF_CURSOR);

        procedure.setParameter(
                "p_origem",
                origem);

        procedure.execute();

        List<Object[]> resultado =
                procedure.getResultList();

        return resultado.stream()
                .map(row -> new UsuarioResponse(
                        ((Number) row[0]).longValue(),
                        converterParaString(row[1]),
                        converterParaString(row[2]),
                        converterParaLocalDate(row[3]),
                        converterParaString(row[4]),
                        converterParaString(row[5]),
                        converterParaString(row[6]),
                        converterParaBoolean(row[7]),
                        converterParaLocalDateTime(row[8]),
                        converterParaLocalDateTime(row[9])))
                .toList();
    }

    private String converterParaString(Object valor) {

        if (valor == null) {
            return null;
        }

        return valor.toString();
    }

    private Boolean converterParaBoolean(Object valor) {

        if (valor == null) {
            return null;
        }

        if (valor instanceof Boolean booleano) {
            return booleano;
        }

        if (valor instanceof Number numero) {
            return numero.intValue() == 1;
        }

        String texto = valor.toString();

        return "1".equals(texto)
                || Boolean.parseBoolean(texto);
    }

    private LocalDate converterParaLocalDate(Object valor) {

        if (valor == null) {
            return null;
        }

        if (valor instanceof LocalDate localDate) {
            return localDate;
        }

        if (valor instanceof LocalDateTime localDateTime) {
            return localDateTime.toLocalDate();
        }

        if (valor instanceof Date sqlDate) {
            return sqlDate.toLocalDate();
        }

        if (valor instanceof Timestamp timestamp) {
            return timestamp
                    .toLocalDateTime()
                    .toLocalDate();
        }

        throw new IllegalArgumentException(
                "Tipo de data não suportado: "
                        + valor.getClass().getName());
    }

    private LocalDateTime converterParaLocalDateTime(
            Object valor) {

        if (valor == null) {
            return null;
        }

        if (valor instanceof LocalDateTime localDateTime) {
            return localDateTime;
        }

        if (valor instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }

        if (valor instanceof Date sqlDate) {
            return sqlDate
                    .toLocalDate()
                    .atStartOfDay();
        }

        throw new IllegalArgumentException(
                "Tipo de data/hora não suportado: "
                        + valor.getClass().getName());
    }
}