WHENEVER SQLERROR EXIT SQL.SQLCODE

CONNECT desafio/desafio123@FREEPDB1

PROMPT ========================================
PROMPT Inicializando schema DESAFIO
PROMPT ========================================

@/opt/desafio/database/01-init.sql
@/opt/desafio/database/02-procedure.sql
@/opt/desafio/database/03-sample-data.sql

PROMPT ========================================
PROMPT Schema DESAFIO inicializado com sucesso
PROMPT ========================================

EXIT