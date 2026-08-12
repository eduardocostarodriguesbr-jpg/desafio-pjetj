CREATE OR REPLACE PROCEDURE buscar_usuarios_por_origem (
    p_origem IN CHAR,
    p_resultado OUT SYS_REFCURSOR
)
AS
BEGIN

    OPEN p_resultado FOR

        SELECT
            u.id AS id,
            u.nome AS nome,
            u.matricula AS matricula,
            u.data_nascimento AS dataNascimento,
            u.email AS email,
            tu.origem AS origem,
            tu.descricao AS tipoUsuario
        FROM usuario u
        INNER JOIN tipo_usuario tu
            ON tu.id = u.tipo_usuario_id
        WHERE tu.origem = p_origem
        ORDER BY u.nome;

END;
/