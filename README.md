# Library API

![CI](https://github.com/Herbert-Monteiro/user-management-api/actions/workflows/ci.yml/badge.svg)

API REST de gerenciamento de biblioteca: cadastro de usuários e livros, empréstimos com cálculo de preço e multa por atraso, autenticação JWT e controle de acesso por perfil (ADMIN/USER).

Projeto de portfólio. O frontend será desenvolvido em uma próxima etapa.

## 🚀 Demo online

**Swagger (teste direto no navegador):**
https://user-management-api-production-94817ec2.up.railway.app/swagger-ui/index.html

> A API roda em plano gratuito e pode "dormir" quando fica sem uso: a primeira requisição pode levar alguns segundos. A raiz (`/`) responde 401 de propósito, porque as rotas exigem token.

**Como testar:**
1. Em `POST /auth/register`, crie um usuário (ou use a conta de demonstração, se eu a tiver passado a você).
2. Em `POST /auth/login`, pegue o token.
3. Clique em **Authorize** (cadeado), cole o token e teste os endpoints.

Deploy no [Railway](https://railway.com) (API via Docker + MySQL gerenciado).

## Funcionalidades

- Autenticação e autorização com JWT
- Perfis ADMIN e USER
- CRUD de livros com controle de estoque
- Empréstimos com preço progressivo por dia e multa composta em caso de atraso
- Exclusão de conta com soft delete (bloqueada se houver empréstimo ativo)
- Paginação nas listagens
- Tratamento global de exceções
- Documentação interativa com Swagger/OpenAPI
- Migrations de banco versionadas com Flyway
- Lock otimista (@Version) no estoque, para evitar empréstimos simultâneos acima da quantidade disponível

## Stack

- Java 17
- Spring Boot 3.5 (Web, Data JPA, Security, Validation)
- MySQL 8
- JWT (jjwt 0.11.5)
- springdoc-openapi (Swagger UI)
- Lombok
- Gradle (wrapper incluso)
- JUnit 5, Mockito e H2 (testes)
- Docker e Docker Compose
- Flyway (migrations)
- Deploy: Railway

## 🐳 Rode com um comando

Pré-requisito: [Docker](https://docs.docker.com/get-docker/) com Docker Compose. Não precisa instalar JDK nem MySQL.

```bash
git clone https://github.com/Herbert-Monteiro/user-management-api.git
cd user-management-api
docker compose up --build
```

O compose sobe o MySQL e depois a API, que cria as tabelas sozinha através das migrations do Flyway. Quando aparecer `Started UserManagementApiApplication` no log, acesse o Swagger: http://localhost:8080/swagger-ui/index.html

> Na primeira vez o download das imagens e o build podem levar alguns minutos. Nas próximas é bem mais rápido.

O banco já vem com **50 livros de exemplo** (migration `V3`), então basta registrar um usuário em `POST /auth/register`, fazer login e começar a testar os empréstimos.

Comandos úteis:

| Comando | O que faz |
|---|---|
| `docker compose up` | Sobe de novo (sem rebuild) |
| `docker compose up --build` | Reconstrói a imagem depois de mudar o código |
| `docker compose logs -f api` | Acompanha os logs da API |
| `docker compose down` | Para tudo (os dados continuam no volume) |
| `docker compose down -v` | Para tudo **e apaga o banco** |

As senhas e o segredo do JWT têm valores padrão só para desenvolvimento. Para trocá-los, crie um `.env` na raiz (veja o `.env.example`):

```bash
cp .env.example .env
```

### Criando o primeiro ADMIN no Docker

Registre-se normalmente e depois rode (troque `root123` pela senha do seu `.env`, se tiver mudado):

```bash
docker compose exec db mysql -uroot -proot123 user_management_api -e "UPDATE users SET role='ADMIN' WHERE email='seu@email.com';"
```

Depois faça login de novo para gerar um token com a nova role.

## Pré-requisitos

- JDK 17
- MySQL 8 em execução
- Git

Não é preciso instalar o Gradle, o projeto usa o wrapper (`gradlew`).

## Como rodar sem Docker (manual)

1. Clone o repositório:

   ```bash
   git clone https://github.com/Herbert-Monteiro/user-management-api.git
   cd user-management-api
   ```

2. Crie o banco de dados no MySQL (vazio):

   ```sql
   CREATE DATABASE user_management_api;
   ```

   As tabelas são criadas automaticamente pelo Flyway quando a aplicação sobe.

   
3. Crie o arquivo de configuração a partir do exemplo:

   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```

   No Windows (PowerShell):

   ```powershell
   copy src\main\resources\application.properties.example src\main\resources\application.properties
   ```

4. Edite o `application.properties` com seus dados:

   | Propriedade | Descrição |
   |---|---|
   | `spring.datasource.username` | Usuário do MySQL |
   | `spring.datasource.password` | Senha do MySQL |
   | `api.security.token.secret` | Segredo do JWT (mínimo de 32 caracteres) |
   | `api.security.token.expiration` | Validade do token em ms (padrão: 3600000 = 1h) |

   O `application.properties` está no `.gitignore` e não deve ser commitado.

5. Execute a aplicação:

   ```bash
   ./gradlew bootRun
   ```

   No Windows: `gradlew.bat bootRun`

6. Acesse o Swagger UI em: http://localhost:8080/swagger-ui/index.html

### Criando o primeiro ADMIN

O cadastro público cria apenas usuários com role USER. Para promover o primeiro administrador, registre-se normalmente e execute no banco:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'seu@email.com';
```

Depois, faça login de novo para gerar um token com a nova role.
## ⚙️ Configuração por variáveis de ambiente (produção)

Em produção, nada é lido de arquivo: tudo vem de variáveis de ambiente. O perfil `prod` (`application-prod.properties`) liga o Flyway, usa `ddl-auto=validate` e lê a porta da variável `PORT`.

| Variável | Descrição |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` para ativar o perfil de produção |
| `PORT` | Porta HTTP (injetada pela plataforma; padrão 8080) |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://HOST:PORTA/NOME_DO_BANCO` |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | Credenciais do banco |
| `API_SECURITY_TOKEN_SECRET` | Segredo do JWT (mínimo 32 caracteres) |
| `API_SECURITY_TOKEN_EXPIRATION` | Validade do token em ms |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Se definidas, criam um ADMIN de demonstração na primeira subida (só no perfil `prod`) |
| `APP_CORS_ALLOWED_ORIGINS` | Origens permitidas para o frontend, separadas por vírgula (padrão: `localhost:5173` e `localhost:3000`) |

## 🧪 Testes

```bash
./gradlew test
```

No Windows: `gradlew.bat test`

Os testes **não precisam de MySQL**: usam H2 em memória, configurado em `src/test/resources/application.properties`. 

O Flyway fica desativado nos testes (as migrations usam sintaxe de MySQL), e o Hibernate cria as tabelas no H2.
Cobertura atual:

- `LoanServiceTest` (JUnit 5 + Mockito + AssertJ): preço por faixas de dias, multa composta, criação de empréstimo com baixa de estoque, devolução com reposição de estoque e regras de permissão (dono x outro usuário x ADMIN)
- `AuthFlowIntegrationTest`: rota protegida sem token é barrada; cadastro, login e acesso com o token
- `BookOptimisticLockTest` : atualização de um livro com versão antiga (`@Version`) é rejeitada com `OptimisticLockingFailureException`, evitando que duas requisições simultâneas sobrescrevam o estoque

## 🗄️ Migrations (Flyway)

O schema do banco é versionado com Flyway. Os scripts ficam em `src/main/resources/db/migration` e são aplicados automaticamente quando a aplicação sobe. O histórico fica na tabela `flyway_schema_history`.

| Arquivo | O que faz |
|---|---|
| `V1__create_tables.sql` | Cria as tabelas `users`, `books` e `loans` |
| `V2__add_loan_indexes.sql` | Cria índices em `loans` para as consultas por usuário e por devolução |
| `V3__seed_books.sql` | Insere 50 livros de exemplo (títulos e autores reais, ISBNs fictícios) |
| `V4__add_book_version.sql` | Adiciona a coluna version em `books` (lock otimista no estoque) |

Regras:

- Nome no formato `V<número>__<descrição>.sql` (dois underscores)
- **Nunca edite uma migration já aplicada** (o Flyway valida o checksum e a aplicação não sobe). Para mudar o schema, crie uma nova versão (`V3__...`)
- O `spring.jpa.hibernate.ddl-auto` fica em `validate`: o Hibernate só confere se as entidades batem com o schema
## 📡 Endpoints

Autenticação via **JWT**: faça login em `/auth/login` e envie o token no header `Authorization: Bearer <token>`.

### Auth (público)

| Método | Rota | Descrição | Sucesso |
|--------|------|-----------|---------|
| POST | `/auth/register` | Cadastra um novo usuário (role USER) | 201 |
| POST | `/auth/login` | Autentica e retorna o token JWT | 200 |

### Usuário logado (USER, ADMIN)

| Método | Rota | Descrição | Sucesso |
|--------|------|-----------|---------|
| GET | `/user/me` | Dados do usuário logado | 200 |
| PUT | `/user/me` | Atualiza nome, CPF, e-mail e data de nascimento | 200 |
| DELETE | `/user/me/delete` | Exclui a própria conta (soft delete) | 204 |
| GET | `/user/me/history` | Histórico de empréstimos do usuário | 200 |

### Livros

| Método | Rota | Acesso | Descrição | Sucesso |
|--------|------|--------|-----------|---------|
| GET | `/books?search=&page=0&size=10` | USER, ADMIN | Lista livros paginados, com busca por título ou autor | 200 |
| GET | `/books/{id}` | USER, ADMIN | Busca livro por ID | 200 |
| POST | `/admin/books` | ADMIN | Cadastra livro | 201 |
| DELETE | `/admin/books/{id}` | ADMIN | Remove livro | 204 |

> Nas listagens paginadas, o parâmetro `size` é limitado a **50** por página (valores maiores são reduzidos para 50).


### Empréstimos

| Método | Rota | Acesso | Descrição | Sucesso |
|--------|------|--------|-----------|---------|
| POST | `/loans` | USER, ADMIN | Cria empréstimo para o usuário logado | 201 |
| PUT | `/loans/{id}/return` | Dono do empréstimo ou ADMIN | Devolve o livro | 200 |
| GET | `/admin/loans/active` | ADMIN | Empréstimos em aberto (paginado) | 200 |
| GET | `/admin/loans/history` | ADMIN | Todos os empréstimos (paginado) | 200 |

### Administração de usuários (ADMIN)

| Método | Rota | Descrição | Sucesso |
|--------|------|-----------|---------|
| POST | `/admin/users` | Cria usuário (pode definir a role) | 201 |
| GET | `/admin/users?page=0&size=10` | Lista usuários ativos (paginado) | 200 |
| PUT | `/admin/users/{id}` | Atualiza usuário (inclui senha) | 200 |
| DELETE | `/admin/users/{id}` | Exclui usuário (soft delete) | 204 |

---

## 🧪 Exemplos de request/response

### Cadastro: `POST /auth/register`

```json
{
  "name": "Maria Silva",
  "cpf": "123.456.789-09",
  "email": "maria@email.com",
  "password": "123456",
  "birthDate": "2000-05-20"
}
```

**201 Created**
```
User created
```

### Login: `POST /auth/login`

```json
{
  "email": "maria@email.com",
  "password": "123456"
}
```

**200 OK**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

### Cadastrar livro (ADMIN): `POST /admin/books`

```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "quantity": 3
}
```

**201 Created**
```json
{
  "id": 1,
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "quantity": 3,
  "createdAt": "2026-11-04T20:15:30"
}
```

### Criar empréstimo: `POST /loans`

```json
{
  "bookId": 1,
  "loanDays": 5
}
```

**201 Created**
```json
{
  "id": 1,
  "userId": 2,
  "userName": "Maria Silva",
  "bookId": 1,
  "bookTitle": "Clean Code",
  "loanDate": "2026-11-04",
  "returnDate": null,
  "loanDays": 5,
  "dailyRate": 2.00,
  "totalPrice": 9.00,
  "totalWithFine": 9.00
}
```

### Devolver livro: `PUT /loans/1/return`

**200 OK**: mesmo formato acima, com `returnDate` preenchido.

### 💰 Regras de preço e multa

- Diária fixa de **R$ 2,00**, com desconto progressivo por faixa de dias:
   - dias 1 a 3: 100% da diária
   - dias 4 a 6: 75%
   - dia 7 em diante: 50%
- Exemplo de 5 dias: 3 × 2,00 + 2 × 1,50 = **R$ 9,00**
- Atraso: multa de **1% ao dia, composta**, aplicada sobre o total (`totalWithFine`)

### ⚠️ Formato dos erros

**400, validação de campos**
```json
{
  "timestamp": "2026-11-04T20:20:11",
  "status": 400,
  "errors": {
    "email": "Invalid email",
    "password": "Password must be at least 6 characters"
  }
}
```

**409, regra de negócio** (também usado para 404, 401 e 403 com seus respectivos status)
```json
{
  "timestamp": "2026-11-04T20:22:45",
  "status": 409,
  "error": "You already have this book on loan"
}
```

| Status | Quando acontece |
|--------|-----------------|
| 400 | Campos inválidos ou JSON malformado |
| 401 | E-mail ou senha incorretos no login, ou requisição sem token, com token inválido ou expirado |
| 403 | Sem permissão (ex.: devolver empréstimo de outro usuário ou USER acessando rota `/admin`)
| 404 | Livro, usuário ou empréstimo não encontrado |
| 409 | Livro sem estoque, empréstimo duplicado, e-mail/CPF/ISBN já cadastrado ou registro alterado por outra requisição ao mesmo tempo (tente novamente)|

---

## 🚧 Melhorias futuras

- Frontend (próxima etapa do projeto)
- Testes de integração para os endpoints de livros e empréstimos

## 📸 Swagger

A documentação interativa fica em `http://localhost:8080/swagger-ui/index.html`.

![Visão geral do Swagger](docs/images/swagger-overview.png)
![Autenticação com o botão Authorize](docs/images/swagger-authorize.png)
![Exemplo de empréstimo](docs/images/swagger-loan.png)