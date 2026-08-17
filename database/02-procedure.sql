CREATE OR REPLACE PROCEDURE buscar_usuarios_por_origem (
    p_origem    IN VARCHAR2,
    p_resultado OUT SYS_REFCURSOR
)
AS
BEGIN

    OPEN p_resultado FOR

        SELECT
            u.id,
            u.nome,
            u.matricula,
            u.data_nascimento,
            u.email,
            t.origem,
            t.descricao,
            u.ativo,
            u.criado_em,
            u.atualizado_em
        FROM usuario u
        INNER JOIN tipo_usuario t
            ON t.id = u.tipo_usuario_id
        WHERE t.origem = p_origem
        ORDER BY u.nome;

END buscar_usuarios_por_origem;
/