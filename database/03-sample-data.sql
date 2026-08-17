INSERT INTO usuario (
    nome,
    matricula,
    data_nascimento,
    email,
    tipo_usuario_id,
    ativo
)
SELECT
    'João Eduardo',
    '100001',
    DATE '1982-05-20',
    'joao.eduardo@exemplo.com',
    id,
    1
FROM tipo_usuario
WHERE origem = 'M';

INSERT INTO usuario (
    nome,
    matricula,
    data_nascimento,
    email,
    tipo_usuario_id,
    ativo
)
SELECT
    'Maria Fernanda',
    '100002',
    DATE '1988-11-10',
    'maria.fernanda@exemplo.com',
    id,
    1
FROM tipo_usuario
WHERE origem = 'F';

INSERT INTO usuario (
    nome,
    matricula,
    data_nascimento,
    email,
    tipo_usuario_id,
    ativo
)
SELECT
    'Carlos Alberto',
    '100003',
    DATE '1975-03-15',
    'carlos.alberto@exemplo.com',
    id,
    1
FROM tipo_usuario
WHERE origem = 'T';

INSERT INTO usuario (
    nome,
    matricula,
    data_nascimento,
    email,
    tipo_usuario_id,
    ativo
)
SELECT
    'Ana Paula',
    NULL,
    DATE '1965-08-22',
    'ana.paula@exemplo.com',
    id,
    0
FROM tipo_usuario
WHERE origem = 'A';

INSERT INTO usuario (
    nome,
    matricula,
    data_nascimento,
    email,
    tipo_usuario_id,
    ativo
)
SELECT
    'Roberto Lima',
    NULL,
    DATE '1958-12-02',
    'roberto.lima@exemplo.com',
    id,
    1
FROM tipo_usuario
WHERE origem = 'P';

COMMIT;