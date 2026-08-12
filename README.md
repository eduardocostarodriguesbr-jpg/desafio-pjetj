# Desafio Técnico PJeRJ - Consulta de Usuários

Aplicação full stack desenvolvida como solução para o desafio técnico de consulta de usuários.

A solução é composta por uma API REST desenvolvida com **Java e Spring Boot**, um frontend desenvolvido com **Angular** e persistência em **MySQL**.

Além dos requisitos funcionais principais, foram implementadas algumas melhorias de arquitetura, como carregamento dinâmico dos tipos de usuário, cache para dados de domínio, autenticação HTTP Basic, documentação da API com Swagger/OpenAPI e testes automatizados.

---

## 1. Visão geral

A aplicação permite consultar usuários de acordo com sua origem/tipo.

O frontend obtém dinamicamente da API os tipos de usuário disponíveis e utiliza a origem selecionada para realizar a consulta.

Fluxo simplificado:

```text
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
   |                   +---- MySQL
   |
   +---- Consulta de usuários
              |
              +---- Service
                     |
                     +---- Repository
                            |
                            +---- MySQL
```

---

## 2. Tecnologias utilizadas

### Backend

- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Cache
- Hibernate
- Maven
- MySQL
- Swagger / OpenAPI
- JUnit
- Mockito

### Frontend

- Angular
- TypeScript
- HttpClient
- RxJS
- Angular HTTP Interceptor
- Vitest
- HTML
- CSS

---

## 3. Estrutura do projeto

```text
desafio-pjetj/
│
├── backend/
│   └── usuarios-api/
│       ├── src/
│       ├── pom.xml
│       └── mvnw.cmd
│
├── frontend/
│   └── usuarios-web/
│       ├── src/
│       ├── package.json
│       └── angular.json
│
└── README.md
```

A separação entre backend e frontend permite que as duas aplicações sejam executadas, testadas e evoluídas independentemente.

---

## 4. Funcionalidades

A solução disponibiliza:

- consulta de usuários por origem;
- carregamento dinâmico dos tipos de usuário;
- exibição dos usuários encontrados em tabela;
- tratamento de consulta sem resultados;
- tratamento de erros de comunicação com a API;
- autenticação HTTP Basic;
- documentação interativa da API;
- cache dos tipos de usuário;
- testes automatizados no backend;
- testes automatizados no frontend.

---

## 5. Pré-requisitos

Para executar o projeto localmente são necessários:

- Java compatível com a versão definida no `pom.xml`;
- MySQL;
- Node.js;
- npm.

O Maven Wrapper está incluído no backend, portanto não é necessário possuir uma instalação global do Maven para executar o projeto.

---

## 6. Banco de dados

Antes de iniciar o backend, o banco MySQL utilizado pela aplicação deve estar disponível.

Configure as variáveis de ambiente correspondentes à sua instalação local.

### PowerShell

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="sua_senha_mysql"
```

Caso sua configuração utilize outras propriedades de conexão definidas no `application.properties`, ajuste-as conforme o ambiente.

> A senha real do banco de dados não deve ser versionada no repositório.

---

## 7. Configuração do backend

O arquivo:

```text
backend/usuarios-api/src/main/resources/application.properties
```

utiliza variáveis de ambiente para dados sensíveis da conexão com o banco.

Exemplo:

```properties
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
```

A autenticação da API também permite sobrescrever as credenciais por variáveis de ambiente:

```properties
app.security.user=${API_USER:admin}
app.security.password=${API_PASSWORD:admin123}
```

Nesse formato:

- `API_USER` pode sobrescrever o usuário padrão;
- `API_PASSWORD` pode sobrescrever a senha padrão;
- caso as variáveis não sejam fornecidas, os valores locais padrão são utilizados.

Opcionalmente:

```powershell
$env:API_USER="admin"
$env:API_PASSWORD="admin123"
```

Os valores padrão existem apenas para simplificar a avaliação e execução local do desafio.

---

## 8. Executando o backend

Abra um terminal:

```powershell
cd backend\usuarios-api
```

Configure as credenciais do banco:

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="sua_senha_mysql"
```

Execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Com a inicialização concluída, a API estará disponível em:

```text
http://localhost:8080
```

---

## 9. Swagger / OpenAPI

Com o backend em execução, a documentação interativa da API pode ser acessada em:

```text
http://localhost:8080/swagger-ui/index.html
```

Os endpoints do Swagger e da especificação OpenAPI foram liberados da autenticação para facilitar a documentação e avaliação da solução.

---

## 10. Autenticação

Os endpoints da aplicação são protegidos utilizando **HTTP Basic Authentication**.

Credenciais padrão para execução local:

```text
Usuário: admin
Senha: admin123
```

Esses valores podem ser sobrescritos utilizando:

```powershell
$env:API_USER="outro_usuario"
$env:API_PASSWORD="outra_senha"
```

### Consideração de segurança

A autenticação Basic foi utilizada como solução simples e compatível com o escopo do desafio.

O frontend é uma aplicação SPA executada no navegador. Portanto, qualquer credencial incluída no bundle do frontend pode ser inspecionada pelo cliente e **não deve ser considerada um segredo**.

Em um ambiente de produção, a estratégia de autenticação deveria ser substituída por uma solução apropriada, como autenticação baseada em tokens e/ou integração com um provedor de identidade.

---

## 11. CORS

O backend permite chamadas originadas pelo frontend local:

```text
http://localhost:4200
```

A configuração permite os métodos necessários e o envio do header:

```text
Authorization
```

utilizado pela autenticação HTTP Basic.

---

## 12. Tipos de usuário dinâmicos

Inicialmente, os tipos poderiam ser representados diretamente no frontend.

A solução foi evoluída para que o Angular consulte os tipos disponíveis diretamente na API.

Dessa forma, o frontend não precisa conhecer previamente todos os valores existentes na tabela de domínio.

Fluxo:

```text
Angular
   |
   | GET tipos de usuário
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
Banco de dados
```

O resultado é utilizado para montar dinamicamente o combo **Tipo de usuário**.

Essa abordagem reduz o acoplamento entre frontend e valores de domínio armazenados no banco.

---

## 13. Cache dos tipos de usuário

Os tipos de usuário representam dados de domínio que tendem a sofrer poucas alterações.

Consultar o banco de dados a cada carregamento seria desnecessário para esse tipo de informação.

Por isso, foi adicionada uma camada de cache no serviço responsável pelos tipos de usuário.

Fluxo após a primeira consulta:

```text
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
Banco de dados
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
Banco não é consultado novamente
```

A habilitação do cache foi isolada em uma configuração específica (`CacheConfig`), evitando acoplar essa responsabilidade diretamente à classe principal da aplicação.

Essa decisão também facilita testes e manutenção da configuração.

---

## 14. Interceptor HTTP

O frontend utiliza um interceptor para centralizar o envio da autenticação.

Em vez de cada service montar manualmente o header:

```text
Authorization: Basic ...
```

o interceptor adiciona a autenticação às requisições destinadas à API.

Isso reduz duplicação de código e mantém os services focados em suas responsabilidades de negócio/comunicação.

---

## 15. Executando o frontend

Em outro terminal:

```powershell
cd frontend\usuarios-web
```

Instale as dependências:

```powershell
npm install
```

Execute:

```powershell
npm start
```

A aplicação ficará disponível em:

```text
http://localhost:4200
```

O backend deve estar em execução para que as consultas funcionem.

---

## 16. Utilizando a aplicação

Com backend e frontend executando:

1. acesse `http://localhost:4200`;
2. aguarde o carregamento dos tipos de usuário;
3. selecione um tipo;
4. clique em **Buscar**;
5. a aplicação enviará a origem selecionada para a API;
6. os usuários encontrados serão apresentados na tabela.

Caso não existam usuários para a origem selecionada, a interface informa que nenhum usuário foi encontrado.

Caso ocorra erro na comunicação com a API, uma mensagem apropriada é apresentada ao usuário.

---

## 17. Testes do backend

Para executar todos os testes:

```powershell
cd backend\usuarios-api
.\mvnw.cmd test
```

Os testes cobrem comportamentos da camada de negócio e decisões relevantes da solução.

### Teste de cache

Existe também um teste específico para validar o comportamento do cache dos tipos de usuário.

Ele comprova que múltiplas chamadas ao serviço não provocam múltiplas consultas ao repository quando o resultado já está armazenado em cache.

Exemplo de execução isolada:

```powershell
.\mvnw.cmd "-Dtest=TipoUsuarioServiceCacheTest" test
```

A verificação garante que o repository seja consultado somente uma vez mesmo quando o serviço é chamado mais de uma vez.

---

## 18. Testes do frontend

Para executar os testes:

```powershell
cd frontend\usuarios-web
npm test -- --watch=false
```

Para visualizar os nomes dos cenários executados:

```powershell
npm test -- --watch=false --reporters=verbose
```

Entre os comportamentos testados estão:

- criação da aplicação;
- renderização da tela;
- consulta de usuários;
- carregamento dos tipos de usuário;
- renderização dos resultados na tabela;
- comportamento quando nenhum usuário é retornado;
- tratamento de erro na consulta;
- tratamento de erro no carregamento dos tipos;
- inclusão da autenticação pelo interceptor.

---

## 19. Decisões técnicas

### Separação em camadas

O backend foi organizado separando responsabilidades entre controller, service e repository.

```text
Controller
   ↓
Service
   ↓
Repository
   ↓
Banco
```

Isso evita concentrar regras de negócio, acesso a dados e protocolo HTTP em uma única classe.

### DTOs

As respostas expostas pela API utilizam estruturas próprias para comunicação, evitando acoplamento desnecessário entre a representação externa e as entidades de persistência.

### Tipos de usuário vindos do backend

Os valores do combo não permanecem hardcoded no Angular.

Isso permite que alterações na tabela de domínio sejam refletidas sem necessidade de modificar o frontend.

### Cache

Dados de domínio pouco mutáveis são bons candidatos a cache.

A implementação reduz consultas repetitivas ao banco e demonstra uma estratégia que pode ser aplicada a outras tabelas de domínio com características semelhantes.

### Interceptor

A responsabilidade pela autenticação das chamadas HTTP foi centralizada, evitando repetição dessa lógica nos services Angular.

### Variáveis de ambiente

Credenciais do banco não são armazenadas diretamente no código-fonte.

A configuração permite que valores dependentes do ambiente sejam fornecidos externamente.

---

## 20. Limitações e possíveis evoluções

A solução foi construída para o escopo de um desafio técnico e pode ser evoluída em diversos pontos.

Possíveis melhorias para um ambiente produtivo:

- substituir HTTP Basic por autenticação baseada em token ou provedor de identidade;
- remover credenciais da aplicação frontend;
- utilizar cache distribuído, como Redis, em cenários com múltiplas instâncias;
- definir política de expiração/invalidação de cache conforme a necessidade do domínio;
- externalizar configurações adicionais de ambiente;
- adicionar paginação para consultas com grande volume de usuários;
- ampliar cobertura de testes;
- adicionar testes end-to-end;
- adicionar observabilidade e métricas;
- containerizar aplicação e banco;
- configurar pipeline de CI/CD.

---

## 21. Execução rápida

### Terminal 1 - Backend

```powershell
cd backend\usuarios-api

$env:DB_USER="root"
$env:DB_PASSWORD="sua_senha_mysql"

.\mvnw.cmd spring-boot:run
```

Backend:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

### Terminal 2 - Frontend

```powershell
cd frontend\usuarios-web

npm install
npm start
```

Frontend:

```text
http://localhost:4200
```

---

## 22. Validação antes da entrega

Backend:

```powershell
cd backend\usuarios-api
.\mvnw.cmd test
```

Frontend:

```powershell
cd frontend\usuarios-web
npm test -- --watch=false --reporters=verbose
```

Os dois conjuntos de testes devem finalizar sem falhas antes da entrega.

---

## Considerações finais

A solução buscou atender ao requisito funcional mantendo responsabilidades bem separadas e uma estrutura simples de compreender e executar.

Além da consulta de usuários, foram adicionadas decisões arquiteturais voltadas à manutenção e evolução da aplicação, principalmente:

- carregamento dinâmico de dados de domínio;
- cache para informações pouco mutáveis;
- centralização da autenticação HTTP;
- externalização de configurações;
- documentação da API;
- tratamento de estados da interface;
- testes automatizados.

O objetivo foi manter a implementação compatível com o tamanho do desafio sem introduzir complexidade desnecessária, mas deixando claros os caminhos de evolução para um cenário de produção.