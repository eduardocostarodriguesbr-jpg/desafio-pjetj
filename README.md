# Desafio Técnico PJeRJ - Consulta de Usuários

Aplicação full stack desenvolvida como solução para o desafio técnico de
consulta de usuários.

A solução é composta por uma API REST desenvolvida com **Java e Spring
Boot**, um frontend desenvolvido com **Angular** e persistência em
**Oracle AI Database Free**.

Além dos requisitos funcionais principais, foram implementadas melhorias
de arquitetura como carregamento dinâmico dos tipos de usuário, cache
para dados de domínio, autenticação HTTP Basic, documentação da API com
Swagger/OpenAPI, integração com procedure Oracle utilizando
`SYS_REFCURSOR` e testes automatizados.

------------------------------------------------------------------------

## 1. Visão geral

A aplicação permite cadastrar e consultar usuários, incluindo consulta
por origem/tipo.

O frontend obtém dinamicamente da API os tipos de usuário disponíveis e
utiliza a origem selecionada para realizar a consulta.

Fluxo simplificado:

``` text
Angular
   |
   | HTTP / Basic Authentication
   v
Spring Boot REST API
   |
   +---- Consulta de tipos de usuário
   |          |
   |          +---- Cache
   |                   |
   |                   +---- Oracle
   |
   +---- Consulta de usuários por origem
              |
              +---- Service
                     |
                     +---- Repository customizado
                            |
                            +---- Procedure Oracle
                                   |
                                   +---- SYS_REFCURSOR
```

------------------------------------------------------------------------

## 2. Tecnologias utilizadas

### Backend

-   Java 21
-   Spring Boot
-   Spring Web MVC
-   Spring Data JPA
-   Spring Security
-   Spring Cache
-   Hibernate
-   Maven / Maven Wrapper
-   Oracle JDBC (`ojdbc11`)
-   Swagger / OpenAPI
-   JUnit
-   Mockito

### Banco de dados

-   Oracle AI Database Free
-   Pluggable Database (PDB): `FREEPDB1`
-   Procedure PL/SQL com retorno via `SYS_REFCURSOR`

### Frontend

-   Angular
-   TypeScript
-   HttpClient
-   RxJS
-   Angular HTTP Interceptor
-   Vitest
-   HTML
-   CSS

------------------------------------------------------------------------

## 3. Estrutura do projeto

``` text
desafio-pjetj/
│
├── backend/
│   └── usuarios-api/
│       ├── src/
│       ├── pom.xml
│       └── mvnw.cmd
│
├── database/
│   ├── 01-init.sql
│   ├── 02-procedure.sql
│   └── 03-sample-data.sql
│
├── frontend/
│   └── usuarios-web/
│       ├── src/
│       ├── package.json
│       └── angular.json
│
└── README.md
```

A separação entre banco, backend e frontend permite que cada parte seja
configurada, executada e testada de forma independente.

------------------------------------------------------------------------

## 4. Funcionalidades

A solução disponibiliza:

-   cadastro de usuários;
-   consulta de usuário por ID;
-   consulta de usuários por origem através de procedure Oracle;
-   carregamento dinâmico dos tipos de usuário;
-   exibição dos usuários encontrados em tabela;
-   tratamento de consulta sem resultados;
-   tratamento de erros de comunicação com a API;
-   autenticação HTTP Basic;
-   documentação interativa da API;
-   cache dos tipos de usuário;
-   testes automatizados no backend;
-   testes automatizados no frontend.

------------------------------------------------------------------------

## 5. Pré-requisitos

Para executar o projeto localmente são necessários:

-   Java 21;
-   Oracle AI Database Free;
-   Node.js;
-   npm.

O Maven Wrapper está incluído no backend, portanto não é necessário
possuir uma instalação global do Maven.

Para administração do Oracle pode ser utilizado o SQL\*Plus
disponibilizado com a instalação do banco.

------------------------------------------------------------------------

## 6. Configuração do Oracle

A aplicação foi validada utilizando o Oracle AI Database Free e a PDB:

``` text
FREEPDB1
```

Para o ambiente local utilizado durante o desenvolvimento foi criado um
usuário/schema específico para a aplicação:

``` text
USUARIOS_APP
```

O avaliador pode utilizar o mesmo nome ou adaptar a configuração
conforme seu ambiente.

### 6.1 Criando o usuário da aplicação

Conecte-se ao Oracle com privilégios administrativos e acesse a PDB
`FREEPDB1`.

Exemplo:

``` sql
ALTER SESSION SET CONTAINER = FREEPDB1;
```

Crie o usuário definindo uma senha de sua preferência:

``` sql
CREATE USER USUARIOS_APP
IDENTIFIED BY "SUA_SENHA";
```

Conceda os privilégios necessários para execução local do desafio:

``` sql
GRANT CREATE SESSION TO USUARIOS_APP;
GRANT CREATE TABLE TO USUARIOS_APP;
GRANT CREATE PROCEDURE TO USUARIOS_APP;
GRANT CREATE SEQUENCE TO USUARIOS_APP;
GRANT UNLIMITED TABLESPACE TO USUARIOS_APP;
```

> A senha acima é apenas um placeholder. Utilize uma senha definida no
> seu ambiente e não a versione no repositório.

### 6.2 Testando a conexão

Exemplo com SQL\*Plus:

``` powershell
sqlplus USUARIOS_APP@localhost:1521/FREEPDB1
```

A conexão utiliza:

``` text
Host: localhost
Porta: 1521
Service Name: FREEPDB1
Usuário: USUARIOS_APP
```

------------------------------------------------------------------------

## 7. Inicialização do banco

Com o usuário `USUARIOS_APP` conectado à `FREEPDB1`, execute os scripts
existentes na pasta `database`.

### 7.1 Estrutura e dados de domínio

``` sql
@C:\caminho\para\desafio-pjetj\database\01-init.sql
```

Esse script cria as tabelas utilizadas pela aplicação e os tipos de
usuário da tabela de domínio.

### 7.2 Procedure de consulta

``` sql
@C:\caminho\para\desafio-pjetj\database\02-procedure.sql
```

A procedure `buscar_usuarios_por_origem` recebe a origem como parâmetro
de entrada e retorna o conjunto de usuários através de um
`SYS_REFCURSOR`.

### 7.3 Massa de dados

``` sql
@C:\caminho\para\desafio-pjetj\database\03-sample-data.sql
```

Esse script adiciona dados de exemplo para facilitar a avaliação da
solução.

### 7.4 Validação

As tabelas podem ser verificadas com:

``` sql
SELECT table_name
FROM user_tables
ORDER BY table_name;
```

A procedure pode ser verificada com:

``` sql
SELECT object_name, object_type, status
FROM user_objects
WHERE object_name = 'BUSCAR_USUARIOS_POR_ORIGEM';
```

O status esperado é:

``` text
VALID
```

------------------------------------------------------------------------

## 8. Configuração do backend

O arquivo:

``` text
backend/usuarios-api/src/main/resources/application.properties
```

utiliza variáveis de ambiente para as credenciais do banco.

A conexão Oracle utiliza o padrão JDBC:

``` text
jdbc:oracle:thin:@//localhost:1521/FREEPDB1
```

As credenciais são fornecidas externamente:

``` properties
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
```

No PowerShell:

``` powershell
$env:DB_USER="USUARIOS_APP"
$env:DB_PASSWORD="senha_definida_no_seu_oracle"
```

A senha real do Oracle não deve ser versionada.

### Credenciais da API

A autenticação HTTP Basic também permite sobrescrever as credenciais por
variáveis de ambiente:

``` properties
app.security.user=${API_USER:admin}
app.security.password=${API_PASSWORD:admin123}
```

Opcionalmente:

``` powershell
$env:API_USER="admin"
$env:API_PASSWORD="admin123"
```

Os valores padrão da API existem apenas para simplificar a execução
local e a avaliação do desafio.

------------------------------------------------------------------------

## 9. Executando o backend

Abra um terminal:

``` powershell
cd backend\usuarios-api
```

Configure as credenciais do Oracle:

``` powershell
$env:DB_USER="USUARIOS_APP"
$env:DB_PASSWORD="senha_definida_no_seu_oracle"
```

Opcionalmente, sobrescreva as credenciais da API:

``` powershell
$env:API_USER="admin"
$env:API_PASSWORD="admin123"
```

Execute:

``` powershell
.\mvnw.cmd spring-boot:run
```

Com a inicialização concluída, a API estará disponível em:

``` text
http://localhost:8080
```

A aplicação utiliza validação do schema pelo Hibernate, permitindo
identificar incompatibilidades entre o modelo JPA e a estrutura
existente no Oracle durante a inicialização.

------------------------------------------------------------------------

## 10. Swagger / OpenAPI

Com o backend em execução, a documentação interativa da API pode ser
acessada em:

``` text
http://localhost:8080/swagger-ui/index.html
```

O Swagger apresenta:

-   descrição dos endpoints;
-   finalidade de cada operação;
-   parâmetros e exemplos;
-   códigos de resposta;
-   modelos de request e response.

Os endpoints da documentação Swagger/OpenAPI foram liberados da
autenticação para facilitar a avaliação.

Os endpoints funcionais da aplicação permanecem protegidos por HTTP
Basic.

------------------------------------------------------------------------

## 11. Autenticação

Os endpoints funcionais são protegidos utilizando **HTTP Basic
Authentication**.

Credenciais padrão para execução local:

``` text
Usuário: admin
Senha: admin123
```

Esses valores podem ser sobrescritos utilizando:

``` powershell
$env:API_USER="outro_usuario"
$env:API_PASSWORD="outra_senha"
```

### Consideração de segurança

A autenticação Basic foi utilizada como solução simples e compatível com
o escopo do desafio.

O frontend é uma SPA executada no navegador. Portanto, qualquer
credencial incluída no bundle do frontend pode ser inspecionada pelo
cliente e não deve ser considerada um segredo.

Em produção, a estratégia deveria ser substituída por autenticação
apropriada, como tokens e/ou integração com um provedor de identidade.

------------------------------------------------------------------------

## 12. CORS

O backend permite chamadas originadas pelo frontend local:

``` text
http://localhost:4200
```

A configuração permite os métodos necessários e o envio do header:

``` text
Authorization
```

utilizado pela autenticação HTTP Basic.

------------------------------------------------------------------------

## 13. Consulta por procedure Oracle

A consulta de usuários por origem é realizada por uma procedure PL/SQL.

Fluxo:

``` text
GET /api/usuarios?origem=E
          |
          v
UsuarioController
          |
          v
UsuarioService
          |
          v
UsuarioRepository customizado
          |
          v
buscar_usuarios_por_origem
          |
          +---- p_origem IN
          |
          +---- p_resultado OUT SYS_REFCURSOR
                         |
                         v
                  UsuarioResponse
```

No backend, a integração utiliza `StoredProcedureQuery`, registrando
explicitamente o parâmetro de entrada e o `REF_CURSOR` de saída.

Essa abordagem deixa explícito o contrato entre Java e PL/SQL e permite
que a procedure retorne zero, um ou vários usuários.

------------------------------------------------------------------------

## 14. Tipos de usuário dinâmicos

Os tipos de usuário não permanecem hardcoded no Angular.

O frontend consulta:

``` text
GET /api/tipos-usuario
```

Fluxo:

``` text
Angular
   |
   v
TipoUsuarioController
   |
   v
TipoUsuarioService
   |
   v
TipoUsuarioRepository
   |
   v
Oracle
```

O resultado é utilizado para montar dinamicamente o combo **Tipo de
usuário**.

Dessa forma, alterações na tabela de domínio podem ser refletidas pela
aplicação sem necessidade de manter uma lista duplicada no frontend.

------------------------------------------------------------------------

## 15. Cache dos tipos de usuário

Os tipos de usuário representam dados de domínio com baixa frequência de
alteração.

Para evitar consultas repetitivas ao Oracle a cada carregamento da tela,
foi adicionada uma camada de cache no serviço responsável por esses
dados.

Fluxo:

``` text
Primeira chamada
Angular
   |
   v
API
   |
   v
Cache MISS
   |
   v
Oracle
   |
   v
Cache

Chamadas seguintes
Angular
   |
   v
API
   |
   v
Cache HIT
   |
   X
Oracle não é consultado novamente
```

A habilitação do cache foi isolada em `CacheConfig`, evitando acoplar
essa responsabilidade diretamente à classe principal da aplicação.

Essa decisão também facilita testes e manutenção.

------------------------------------------------------------------------

## 16. Interceptor HTTP

O frontend utiliza um interceptor para centralizar o envio da
autenticação.

Em vez de cada service montar manualmente:

``` text
Authorization: Basic ...
```

o interceptor adiciona a autenticação às requisições destinadas à API.

Isso reduz duplicação e mantém os services focados em comunicação e
regra da aplicação.

------------------------------------------------------------------------

## 17. Executando o frontend

Em outro terminal:

``` powershell
cd frontend\usuarios-web
```

Instale as dependências:

``` powershell
npm install
```

Execute:

``` powershell
npm start
```

A aplicação ficará disponível em:

``` text
http://localhost:4200
```

O backend deve estar em execução para que as consultas funcionem.

------------------------------------------------------------------------

## 18. Utilizando a aplicação

Com backend e frontend executando:

1.  acesse `http://localhost:4200`;
2.  aguarde o carregamento dos tipos de usuário;
3.  selecione um tipo;
4.  clique em **Buscar**;
5.  a aplicação enviará a origem selecionada para a API;
6.  o backend executará a consulta correspondente;
7.  os usuários encontrados serão apresentados na tabela.

Caso não existam usuários para a origem selecionada, a interface informa
que nenhum usuário foi encontrado.

Caso ocorra erro na comunicação com a API, uma mensagem apropriada é
apresentada ao usuário.

------------------------------------------------------------------------

## 19. Testes do backend

Para executar todos os testes:

``` powershell
cd backend\usuarios-api
.\mvnw.cmd test
```

Os testes cobrem comportamentos da camada de negócio e decisões
relevantes da solução.

### Teste de cache

Existe um teste específico para validar o cache dos tipos de usuário.

Exemplo:

``` powershell
.\mvnw.cmd "-Dtest=TipoUsuarioServiceCacheTest" test
```

O teste comprova que múltiplas chamadas ao serviço não provocam
múltiplas consultas ao repository quando o resultado já está armazenado
em cache.

------------------------------------------------------------------------

## 20. Testes do frontend

Para executar os testes:

``` powershell
cd frontend\usuarios-web
npm test -- --watch=false
```

Para visualizar os nomes dos cenários:

``` powershell
npm test -- --watch=false --reporters=verbose
```

Entre os comportamentos testados estão:

-   criação da aplicação;
-   renderização da tela;
-   consulta de usuários;
-   carregamento dos tipos de usuário;
-   renderização dos resultados;
-   comportamento sem usuários;
-   tratamento de erro na consulta;
-   tratamento de erro no carregamento dos tipos;
-   inclusão da autenticação pelo interceptor.

------------------------------------------------------------------------

## 21. Decisões técnicas

### Separação em camadas

O backend separa responsabilidades entre controller, service e
repository.

``` text
Controller
   ↓
Service
   ↓
Repository
   ↓
Oracle
```

### DTOs

A API utiliza DTOs próprios para entrada e saída, evitando expor
diretamente as entidades JPA e reduzindo o acoplamento entre
persistência e contrato HTTP.

### Procedure Oracle

A busca por origem utiliza uma procedure PL/SQL com `SYS_REFCURSOR`,
mantendo explícito o contrato de entrada e o conjunto de resultados
retornado ao backend.

### Tipos de usuário vindos do backend

Os valores do combo não ficam hardcoded no Angular.

A tabela de domínio é a fonte dos tipos disponíveis, reduzindo
duplicação de regra entre banco, backend e frontend.

### Cache

Dados de domínio pouco mutáveis são bons candidatos a cache.

A implementação evita acessos repetitivos ao banco para informações que
raramente mudam.

### Interceptor

A responsabilidade pela autenticação das chamadas HTTP foi centralizada
no frontend, evitando repetição nos services Angular.

### Variáveis de ambiente

As credenciais do banco não são armazenadas diretamente no código-fonte.

A configuração permite que valores dependentes do ambiente sejam
fornecidos externamente.

### Validação do schema

O Hibernate valida a compatibilidade entre as entidades e o schema
existente, sem depender da criação automática das tabelas pela
aplicação.

------------------------------------------------------------------------

## 22. Limitações e possíveis evoluções

A solução foi construída para o escopo de um desafio técnico.

Possíveis evoluções para um ambiente produtivo:

-   substituir HTTP Basic por autenticação baseada em token ou provedor
    de identidade;
-   remover credenciais da aplicação frontend;
-   utilizar cache distribuído, como Redis, em cenários com múltiplas
    instâncias;
-   definir política de expiração/invalidação do cache;
-   adicionar paginação para consultas com grande volume de usuários;
-   avaliar índices e planos de execução conforme o crescimento do
    volume de dados;
-   ampliar cobertura de testes;
-   adicionar testes end-to-end;
-   adicionar observabilidade e métricas;
-   containerizar aplicação e banco;
-   configurar pipeline de CI/CD;
-   externalizar segredos em solução apropriada de gerenciamento de
    credenciais.

------------------------------------------------------------------------

## 23. Execução rápida

### 1. Banco

Garanta que o Oracle esteja disponível e que o usuário da aplicação
tenha sido criado na `FREEPDB1`.

Conecte:

``` powershell
sqlplus USUARIOS_APP@localhost:1521/FREEPDB1
```

Execute:

``` sql
@C:\caminho\para\desafio-pjetj\database\01-init.sql
@C:\caminho\para\desafio-pjetj\database\02-procedure.sql
@C:\caminho\para\desafio-pjetj\database\03-sample-data.sql
```

### 2. Backend

``` powershell
cd backend\usuarios-api

$env:DB_USER="USUARIOS_APP"
$env:DB_PASSWORD="senha_definida_no_seu_oracle"

.\mvnw.cmd spring-boot:run
```

Backend:

``` text
http://localhost:8080
```

Swagger:

``` text
http://localhost:8080/swagger-ui/index.html
```

### 3. Frontend

``` powershell
cd frontend\usuarios-web

npm install
npm start
```

Frontend:

``` text
http://localhost:4200
```

------------------------------------------------------------------------

## 24. Validação antes da entrega

Backend:

``` powershell
cd backend\usuarios-api
.\mvnw.cmd test
```

Frontend:

``` powershell
cd frontend\usuarios-web
npm test -- --watch=false --reporters=verbose
```

Os dois conjuntos de testes devem finalizar sem falhas antes da entrega.

Também é recomendado validar pelo Swagger:

-   cadastro de usuário;
-   consulta por ID;
-   consulta por origem;
-   listagem dos tipos de usuário.

------------------------------------------------------------------------

## Considerações finais

A solução buscou atender ao requisito funcional mantendo
responsabilidades bem separadas e uma estrutura simples de compreender,
executar e avaliar.

Além das funcionalidades principais, foram incorporadas decisões
voltadas à manutenção e evolução da aplicação:

-   persistência em Oracle;
-   procedure PL/SQL com `SYS_REFCURSOR`;
-   carregamento dinâmico de dados de domínio;
-   cache para informações pouco mutáveis;
-   centralização da autenticação HTTP;
-   externalização de configurações;
-   documentação da API;
-   tratamento dos estados da interface;
-   testes automatizados.

O objetivo foi manter a implementação compatível com o tamanho do
desafio, evitando complexidade desnecessária e deixando claros os
caminhos de evolução para um cenário de produção.