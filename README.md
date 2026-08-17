# Desafio Técnico PJeRJ - Consulta e Gestão de Usuários

Aplicação full stack desenvolvida como solução para o desafio técnico de consulta de usuários.

A solução utiliza **Java 21 + Spring Boot** no backend, **Angular** no frontend e **Oracle AI Database Free** para persistência.

Além da implementação original do desafio, o projeto contém uma evolução opcional denominada **V2 Plus**, criada após a conclusão do MVP para demonstrar possíveis extensões da solução sem alterar a proposta original.

---

## 1. Visão geral

O projeto foi desenvolvido em duas etapas.

### MVP

A versão inicial atende ao escopo principal do desafio, incluindo:

- cadastro de usuários;
- consulta de usuário por ID;
- consulta de usuários por origem;
- procedure Oracle com `SYS_REFCURSOR`;
- carregamento dinâmico dos tipos de usuário;
- cache dos tipos de usuário;
- autenticação HTTP Basic;
- Swagger/OpenAPI;
- frontend Angular;
- testes automatizados.

### V2 Plus

Após a conclusão do MVP, a solução foi evoluída com funcionalidades adicionais:

- edição de usuários;
- ativação e inativação;
- pesquisa com múltiplos filtros;
- paginação e ordenação;
- validações de entrada ampliadas;
- tratamento específico das mensagens de validação;
- unicidade de e-mail e matrícula;
- proteção de unicidade também no Oracle;
- Oracle executável via Docker;
- bootstrap reproduzível do banco;
- script de verificação do schema;
- ampliação da suíte de testes.

A V2 Plus representa uma evolução opcional do desafio, não uma alteração do escopo originalmente solicitado.

---

## 2. Tecnologias utilizadas

### Backend

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Spring Security
- Spring Cache
- Hibernate
- Jakarta Bean Validation
- Maven / Maven Wrapper
- Oracle JDBC (`ojdbc11`)
- Swagger / OpenAPI
- JUnit
- Mockito

### Banco de dados

- Oracle AI Database Free
- Oracle Free via Docker
- PDB `FREEPDB1`
- SQL / PL/SQL
- Procedure com `SYS_REFCURSOR`

### Frontend

- Angular
- TypeScript
- HttpClient
- RxJS
- Angular HTTP Interceptor
- HTML / CSS
- Vitest

### Infraestrutura local

- Docker / Docker Compose
- PowerShell

---

## 3. Estrutura do projeto

```text
desafio-pjetj/
|
+-- backend/
|   +-- usuarios-api/
|       +-- src/
|       +-- pom.xml
|       +-- mvnw
|       +-- mvnw.cmd
|
+-- database/
|   +-- 00-docker-init.sql
|   +-- 01-init.sql
|   +-- 02-procedure.sql
|   +-- 03-sample-data.sql
|   +-- 99-verify.sql
|
+-- frontend/
|   +-- usuarios-web/
|       +-- src/
|       +-- package.json
|       +-- angular.json
|
+-- scripts/
|   +-- verify-database.ps1
|
+-- compose.yaml
+-- README.md
```

---

# 4. Execução rápida com Docker

**Este é o caminho recomendado para avaliação da V2 Plus.**

Ele evita a necessidade de instalar e configurar manualmente o Oracle na máquina do avaliador.

## 4.1 Pré-requisitos

- Java 21
- Node.js e npm
- Docker Desktop

O Maven Wrapper já está incluído no backend, portanto não é necessário instalar Maven globalmente.

## 4.2 Subir o Oracle

Na raiz do projeto:

```powershell
docker compose up -d
```

O `compose.yaml` utiliza a imagem:

```text
gvenzl/oracle-free:latest
```

e cria o container:

```text
desafio-pjetj-oracle
```

Configuração padrão:

```text
Host: localhost
Porta no host: 1522
Porta no container: 1521
Service Name: FREEPDB1
Usuário da aplicação: desafio
Senha local: desafio123
```

O fluxo é:

```text
Backend no Windows
       |
       v
localhost:1522
       |
       v
Docker
       |
       v
Oracle:1521 / FREEPDB1
```

As credenciais acima existem apenas para o ambiente local reproduzível do desafio.

## 4.3 Bootstrap do banco

O ambiente Docker utiliza `database/00-docker-init.sql` para preparar o schema da aplicação.

A estrutura funcional permanece organizada nos scripts:

```text
01-init.sql
02-procedure.sql
03-sample-data.sql
```

Eles criam a estrutura, dados de domínio, índices de unicidade, procedure e massa de exemplo.

O volume Docker `oracle-data` preserva os dados entre reinicializações.

## 4.4 Verificar o banco

Com o container em execução, a V2 Plus disponibiliza:

```powershell
.\scripts\verify-database.ps1
```

O helper utiliza `database/99-verify.sql` para facilitar a inspeção do schema, objetos, procedure, índices e dados esperados.

O `compose.yaml` também configura um **healthcheck** para o Oracle. O script `verify-database.ps1` aguarda automaticamente duas etapas antes de executar a auditoria:

1. o container Oracle atingir o estado `healthy`;
2. o schema da aplicação estar disponível.

Por isso, após `docker compose up -d`, o comando de verificação pode ser executado imediatamente. Não é necessário estimar manualmente o tempo de inicialização do Oracle.

Em uma primeira criação do volume, a inicialização pode levar alguns minutos. Durante esse período, o script informa o progresso das tentativas e prossegue automaticamente assim que banco e schema estiverem prontos.

## 4.5 Executar os testes do backend

```powershell
cd backend\usuarios-api
.\mvnw.cmd clean test
```

Todos os testes devem finalizar sem falhas.

## 4.6 Executar o backend

```powershell
.\mvnw.cmd spring-boot:run
```

API:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

## 4.7 Executar o frontend

Em outro terminal, a partir da raiz:

```powershell
cd frontend\usuarios-web
npm install
npm start
```

Frontend:

```text
http://localhost:4200
```

Credenciais HTTP Basic locais:

```text
Usuário: admin
Senha: admin123
```

---

# 5. Oracle local como alternativa

A solução também foi validada com uma instalação local do Oracle AI Database Free.

Nesse cenário, a porta normalmente utilizada é `1521`, em vez da porta `1522` exposta pelo Docker.

## 5.1 Criar um schema limpo

Exemplo:

```powershell
sqlplus / as sysdba
```

No SQL*Plus:

```sql
ALTER SESSION SET CONTAINER = FREEPDB1;

CREATE USER desafio_v2 IDENTIFIED BY desafio123;

GRANT CONNECT, RESOURCE TO desafio_v2;

ALTER USER desafio_v2
QUOTA UNLIMITED ON USERS;
```

Os nomes e credenciais podem ser adaptados ao ambiente do avaliador.

## 5.2 Executar os scripts

A partir da raiz do projeto:

```powershell
sqlplus desafio_v2/desafio123@localhost:1521/FREEPDB1
```

No SQL*Plus:

```sql
@database/01-init.sql
@database/02-procedure.sql
@database/03-sample-data.sql
@database/99-verify.sql
```

O `00-docker-init.sql` não é necessário nessa opção, pois é específico da preparação do container.

---

# 6. Configuração do backend

O arquivo:

```text
backend/usuarios-api/src/main/resources/application.properties
```

possui defaults voltados ao ambiente Docker:

```properties
spring.datasource.url=${DB_URL:jdbc:oracle:thin:@//localhost:1522/FREEPDB1}
spring.datasource.username=${DB_USER:desafio}
spring.datasource.password=${DB_PASSWORD:desafio123}
```

Por isso, ao utilizar a opção Docker recomendada, não é necessário configurar manualmente variáveis de ambiente.

Para utilizar outro Oracle:

```powershell
$env:DB_URL="jdbc:oracle:thin:@//localhost:1521/FREEPDB1"
$env:DB_USER="desafio_v2"
$env:DB_PASSWORD="desafio123"
```

As variáveis de ambiente sobrescrevem os defaults.

As credenciais default são exclusivamente de desenvolvimento/demonstração e não representam uma estratégia de gerenciamento de segredos para produção.

---

## 6.1 Validação do schema

O projeto utiliza:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

O Hibernate não cria as tabelas.

Na inicialização, ele valida a compatibilidade das entidades JPA com o schema existente. A estrutura do banco permanece explicitamente controlada pelos scripts SQL.

---

# 7. Funcionalidades da V2 Plus

A evolução disponibiliza:

- cadastro;
- consulta individual;
- consulta por origem;
- pesquisa geral;
- filtros combináveis;
- paginação;
- ordenação;
- edição;
- ativação e inativação;
- carregamento dinâmico dos tipos de usuário;
- mensagens de validação por campo;
- tratamento de erros de negócio.

---

# 8. Validações

## Nome

- obrigatório;
- não pode conter apenas espaços;
- máximo de 150 caracteres.

## Matrícula

- opcional;
- máximo de 30 caracteres;
- quando informada, deve ser única.

## Data de nascimento

- obrigatória;
- deve ser anterior à data atual.

Datas atuais ou futuras são rejeitadas.

## E-mail

- obrigatório;
- deve possuir formato válido;
- máximo de 150 caracteres;
- deve ser único sem diferenciação entre maiúsculas e minúsculas.

## Tipo de usuário

- obrigatório;
- código com exatamente um caractere;
- o código deve existir na tabela de domínio.

---

# 9. Integridade de e-mail e matrícula

A unicidade é protegida tanto na aplicação quanto no Oracle.

No banco:

```sql
CREATE UNIQUE INDEX uk_usuario_email_lower
    ON usuario (LOWER(email));

CREATE UNIQUE INDEX uk_usuario_matricula
    ON usuario (matricula);
```

O índice baseado em `LOWER(email)` impede duplicidade de e-mail com diferenças apenas de maiúsculas/minúsculas.

Na edição, o próprio registro é desconsiderado pela validação do service, permitindo manter seu e-mail e sua matrícula atuais.

---

# 10. Pesquisa, filtros, paginação e ordenação

A pesquisa permite combinar critérios como:

```text
Nome
Matrícula
E-mail
Tipo/origem
Status
```

A implementação utiliza Spring Data JPA Specifications para compor dinamicamente os filtros aplicáveis.

A consulta também suporta paginação e ordenação, evitando a necessidade de carregar todos os registros em memória.

---

# 11. Ativação e inativação

A aplicação utiliza status lógico para preservar os registros.

Um usuário pode estar:

```text
Ativo
Inativo
```

A alteração de status não remove fisicamente o usuário do banco.

---

# 12. Consulta por procedure Oracle

A consulta específica por origem continua disponível através da procedure PL/SQL com `SYS_REFCURSOR`.

Fluxo:

```text
UsuarioController
       |
       v
UsuarioService
       |
       v
Repository customizado
       |
       v
buscar_usuarios_por_origem
       |
       +-- p_origem IN
       |
       +-- p_resultado OUT SYS_REFCURSOR
```

No backend, a integração utiliza `StoredProcedureQuery`.

---

# 13. Tipos de usuário dinâmicos e cache

Os tipos de usuário não ficam hardcoded no Angular.

O frontend consulta:

```text
GET /api/tipos-usuario
```

A tabela de domínio no Oracle é a fonte dos valores disponíveis.

Como esses dados possuem baixa frequência de alteração, o serviço utiliza cache para evitar consultas repetitivas ao banco.

---

# 14. Swagger / OpenAPI

Com o backend rodando:

```text
http://localhost:8080/swagger-ui/index.html
```

A documentação permite consultar endpoints, parâmetros, modelos, requests, responses e códigos HTTP.

A documentação Swagger/OpenAPI é liberada da autenticação para facilitar a avaliação.

Os endpoints funcionais permanecem protegidos.

---

# 15. Segurança

A API utiliza HTTP Basic Authentication.

Defaults locais:

```text
Usuário: admin
Senha: admin123
```

Podem ser sobrescritos:

```powershell
$env:API_USER="outro_usuario"
$env:API_PASSWORD="outra_senha"
```

HTTP Basic foi utilizado por simplicidade e compatibilidade com o escopo do desafio.

Em produção, seria recomendável substituir essa abordagem por autenticação baseada em token e/ou provedor de identidade e utilizar gerenciamento apropriado de segredos.

---

# 16. CORS e interceptor HTTP

O backend permite chamadas do frontend local em:

```text
http://localhost:4200
```

O Angular utiliza um interceptor para centralizar o envio do header de autenticação HTTP Basic, evitando duplicação nos services.

---

# 17. Testes automatizados do backend

Execute:

```powershell
cd backend\usuarios-api
.\mvnw.cmd clean test
```

## UsuarioServiceTest

A suíte cobre cenários de negócio como:

- cadastro válido;
- origem inválida;
- e-mail duplicado;
- matrícula duplicada;
- matrícula opcional;
- busca por ID;
- usuário inexistente;
- atualização;
- manutenção do próprio e-mail;
- manutenção da própria matrícula;
- tentativa de utilizar e-mail de outro usuário;
- tentativa de utilizar matrícula de outro usuário;
- ativação;
- inativação;
- pesquisa paginada;
- busca por origem.

## UsuarioRequestValidationTest

Valida o contrato de entrada, incluindo:

- obrigatoriedade;
- limites de tamanho;
- formato do e-mail;
- data de nascimento atual/futura;
- matrícula opcional;
- tamanho da origem.

## TipoUsuarioServiceCacheTest

Comprova que chamadas repetidas ao serviço não geram consultas repetitivas ao repository quando o resultado já está armazenado em cache.

---

# 18. Testes do frontend

```powershell
cd frontend\usuarios-web
npm test -- --watch=false
```

A suíte da V2 Plus foi atualizada para acompanhar as funcionalidades atuais do componente, incluindo pesquisa, paginação, cadastro, edição, alteração de status, validações e tratamento de erros.

No fechamento desta versão, a execução validada apresentou:

```text
Test Files  4 passed
Tests       30 passed
```

Para saída detalhada:

```powershell
npm test -- --watch=false --reporters=verbose
```

---

# 19. Decisões técnicas

## Separação em camadas

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
Oracle
```

## DTOs

A API utiliza DTOs próprios para entrada e saída, evitando expor diretamente entidades JPA.

## Specifications

Os filtros opcionais são montados dinamicamente com Spring Data JPA Specifications, evitando uma proliferação de métodos específicos para cada combinação de pesquisa.

## Validação do schema

O Hibernate utiliza `validate`. A estrutura é criada pelos scripts SQL, não automaticamente pelo ORM.

## Docker

O Oracle foi disponibilizado via Docker para tornar a avaliação mais reproduzível e reduzir dependências da máquina local.

O container possui healthcheck e o script de verificação aguarda automaticamente a disponibilidade do Oracle e do schema da aplicação. Essa decisão evita depender de uma espera manual ou de um tempo fixo de inicialização, que pode variar conforme a máquina utilizada.

A alternativa com Oracle instalado localmente permanece suportada.

---

# 20. Limitações e possíveis evoluções

Para um cenário produtivo, poderiam ser avaliados:

- autenticação baseada em token ou provedor de identidade;
- gerenciamento externo de segredos;
- cache distribuído;
- política de expiração/invalidação do cache;
- testes de integração com Oracle;
- testes end-to-end;
- observabilidade e métricas;
- containerização também do backend e frontend;
- pipeline de CI/CD;
- migrations versionadas com Flyway ou Liquibase;
- avaliação de índices e planos de execução com maior volume de dados.

Esses itens não foram adicionados para evitar complexidade desnecessária ao contexto do desafio.

---

# 21. Checklist rápido de avaliação

## Banco

```powershell
docker compose up -d
.\scripts\verify-database.ps1
```

## Backend

```powershell
cd backend\usuarios-api
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

## Frontend

```powershell
cd frontend\usuarios-web
npm install
npm test -- --watch=false
npm start
```

## Acessos

```text
Frontend
http://localhost:4200

Backend
http://localhost:8080

Swagger
http://localhost:8080/swagger-ui/index.html
```

## Validação funcional sugerida

- listagem;
- paginação;
- ordenação;
- filtros;
- cadastro;
- edição;
- e-mail duplicado;
- matrícula duplicada;
- data de nascimento atual/futura;
- ativação/inativação;
- consulta por origem;
- carregamento dos tipos de usuário.

---

# Considerações finais

O MVP foi desenvolvido para atender ao escopo funcional do desafio mantendo uma arquitetura simples, executável e fácil de avaliar.

Após sua conclusão, a **V2 Plus** foi desenvolvida como evolução opcional, explorando maior robustez funcional e operacional.

Entre as principais evoluções estão:

- CRUD ampliado;
- pesquisa paginada;
- filtros e ordenação;
- validações;
- proteção de unicidade;
- ativação e inativação;
- Oracle reproduzível via Docker;
- suporte alternativo a Oracle local;
- verificação do banco;
- ampliação dos testes.

O objetivo da V2 Plus é demonstrar caminhos naturais de evolução da solução sem transformar o desafio em uma arquitetura desnecessariamente complexa.
