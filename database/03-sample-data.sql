USE desafio_pjetj;

INSERT INTO usuario (
    nome,
    matricula,
    data_nascimento,
    email,
    tipo_usuario_id
)
SELECT
    'Ana Souza',
    '100001',
    '1985-04-12',
    'ana.souza@exemplo.com',
    id
FROM tipo_usuario
WHERE origem = 'M';

INSERT INTO usuario (
    nome,
    matricula,
    data_nascimento,
    email,
    tipo_usuario_id
)
SELECT
    'Carlos Lima',
    '200001',
    '1990-08-23',
    'carlos.lima@exemplo.com',
    id
FROM tipo_usuario
WHERE origem = 'F';

INSERT INTO usuario (
    nome,
    matricula,
    data_nascimento,
    email,
    tipo_usuario_id
)
SELECT
    'Mariana Costa',
    NULL,
    '1995-11-05',
    'mariana.costa@exemplo.com',
    id
FROM tipo_usuario
WHERE origem = 'E';

INSERT INTO usuario (
    nome,
    matricula,
    data_nascimento,
    email,
    tipo_usuario_id
)
SELECT
    'Pedro Alves',
    NULL,
    '1988-02-17',
    'pedro.alves@exemplo.com',
    id
FROM tipo_usuario
WHERE origem = 'E';