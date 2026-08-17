SET LINESIZE 200
SET PAGESIZE 100
SET TRIMSPOOL ON
SET TAB OFF
SET FEEDBACK ON
SET HEADING ON

COLUMN table_name FORMAT A25
COLUMN object_name FORMAT A35
COLUMN object_type FORMAT A18
COLUMN status FORMAT A10
COLUMN nome FORMAT A30
COLUMN matricula FORMAT A15
COLUMN email FORMAT A40
COLUMN index_name FORMAT A35
COLUMN uniqueness FORMAT A12

PROMPT
PROMPT ========================================
PROMPT SCHEMA ATUAL
PROMPT ========================================

SHOW USER

PROMPT
PROMPT ========================================
PROMPT TABELAS
PROMPT ========================================

SELECT
    table_name
FROM user_tables
ORDER BY table_name;

PROMPT
PROMPT ========================================
PROMPT OBJETOS E STATUS
PROMPT ========================================

SELECT
    object_name,
    object_type,
    status
FROM user_objects
WHERE object_type IN (
    'TABLE',
    'PROCEDURE',
    'INDEX'
)
ORDER BY object_type, object_name;

PROMPT
PROMPT ========================================
PROMPT QUANTIDADE DE TIPOS DE USUARIO
PROMPT ========================================

SELECT
    COUNT(*) AS total_tipos
FROM tipo_usuario;

PROMPT
PROMPT ========================================
PROMPT QUANTIDADE DE USUARIOS
PROMPT ========================================

SELECT
    COUNT(*) AS total_usuarios
FROM usuario;

PROMPT
PROMPT ========================================
PROMPT USUARIOS
PROMPT ========================================

SELECT
    id,
    nome,
    matricula,
    email,
    ativo
FROM usuario
ORDER BY id;

PROMPT
PROMPT ========================================
PROMPT INDICES DA TABELA USUARIO
PROMPT ========================================

SELECT
    index_name,
    uniqueness
FROM user_indexes
WHERE table_name = 'USUARIO'
ORDER BY index_name;

PROMPT
PROMPT ========================================
PROMPT VALIDACAO CONCLUIDA
PROMPT ========================================exit