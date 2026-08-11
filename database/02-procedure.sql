USE desafio_pjetj;

DROP PROCEDURE IF EXISTS buscar_usuarios_por_origem;

DELIMITER $$

CREATE PROCEDURE buscar_usuarios_por_origem(
    IN p_origem CHAR(1)
)
BEGIN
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
END $$

DELIMITER ;