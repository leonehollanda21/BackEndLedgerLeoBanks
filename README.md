# 🏦 LeoBanks — Ledger Microservice

> Microsserviço financeiro responsável pelo **controle de contas correntes e lançamentos** (ledger) dos clientes LeoBanks.  
> Construído com **Java 21 + Spring Boot 3.3**, banco de dados **PostgreSQL**, cache **Redis** e mensageria **RabbitMQ**.

---

## ⚡ Quick Start — Como rodar localmente

### Pré-requisitos

| Ferramenta | Versão |
|---|---|
| Java | 21 (LTS) |
| Maven | 3.9+ |
| Docker Desktop | qualquer versão recente |

### 1. Suba a infraestrutura (PostgreSQL + Redis + RabbitMQ)

```bash
cd BackEndLedgerLeoBanks
docker compose up -d
```

> Isso sobe automaticamente o PostgreSQL (porta 5432), Redis (6379) e RabbitMQ (5672 / painel 15672).

Verifique se os containers subiram:

```bash
docker compose ps
```

### 2. Rode a aplicação Spring Boot

```bash
mvn spring-boot:run
```

A API estará disponível em **http://localhost:8081/api**  
Swagger UI: **http://localhost:8081/api/swagger-ui.html**

### 3. Parar os serviços

```bash
# Mantém os dados
docker compose down

# Apaga os volumes (reseta o banco)
docker compose down -v
```

---


## 📋 Índice

- [Visão Geral](#-visão-geral)
- [Arquitetura](#-arquitetura)
- [Stack de Tecnologias](#-stack-de-tecnologias)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Modelos de Dados (Banco de Dados)](#-modelos-de-dados-banco-de-dados)
- [Endpoints da API](#-endpoints-da-api)
- [Regras de Negócio](#-regras-de-negócio)
- [Eventos de Mensageria (RabbitMQ)](#-eventos-de-mensageria-rabbitmq)
- [Cache (Redis)](#-cache-redis)
- [Como Rodar a Aplicação](#-como-rodar-a-aplicação)
- [Variáveis de Ambiente](#-variáveis-de-ambiente)
- [Documentação Interativa (Swagger)](#-documentação-interativa-swagger)
- [Monitoramento (Actuator)](#-monitoramento-actuator)
- [Testando com Postman](#-testando-com-postman)

---

## 🎯 Visão Geral

O **Ledger Service** é um dos microsserviços centrais da plataforma **LeoBanks**. Sua responsabilidade é:

- **Abrir e gerenciar contas correntes** de clientes
- **Registrar lançamentos financeiros** (depósitos, saques, transferências) de forma imutável e auditável
- **Emitir eventos de domínio** para o restante do ecossistema sempre que o saldo de uma conta for alterado
- **Expor o extrato bancário** paginado de cada conta

> ⚠️ O `customerId` (ID do cliente) é referenciado mas **não gerenciado** por este serviço — ele é proprietário por um serviço externo de Cadastro/KYC. O Ledger confia que o ID informado é válido.

---

## 🏗️ Arquitetura

```
┌──────────────────────────────────────────────────────────┐
│                     LeoBanks Ledger                      │
│                                                          │
│  HTTP Request ──► Controller ──► Service ──► Repository  │
│                        │                        │        │
│                    Validação               PostgreSQL     │
│                        │                                  │
│                    Mapper (DTO)         Cache (Redis)     │
│                        │                                  │
│               EventPublisherService ──► RabbitMQ         │
└──────────────────────────────────────────────────────────┘
```

O serviço segue a arquitetura clássica em camadas do Spring Boot:

| Camada           | Responsabilidade                                                    |
| ---------------- | ------------------------------------------------------------------- |
| **Controller**   | Recebe requisições HTTP, valida DTOs, delega ao Service             |
| **Service**      | Contém a lógica de negócio, orquestra entidades e repositórios      |
| **Domain/Model** | Entidades com regras de negócio encapsuladas (DDD Rich Model)       |
| **Repository**   | Acesso ao banco de dados via Spring Data JPA                        |
| **Mapper**       | Conversão entre entidades de domínio e DTOs (MapStruct)             |
| **Config**       | Configurações de infraestrutura (Redis, RabbitMQ, Jackson, OpenAPI) |
| **Exception**    | Tratamento centralizado de erros com respostas padronizadas         |

---

## 🛠️ Stack de Tecnologias

### ☕ Java 21 + Spring Boot 3.3.5

Linguagem e framework principal. O Java 21 traz melhorias de performance e recursos modernos da linguagem. O Spring Boot elimina boilerplate e fornece autoconfiguração para toda a infraestrutura.

### 🐘 PostgreSQL 16

Banco de dados relacional robusto, ideal para sistemas financeiros que exigem:

- **Transações ACID** — garante que depósitos/saques nunca resultem em estado inconsistente
- **Constraints de integridade** — exemplo: saldo nunca pode ficar negativo (`CHECK balance >= 0`)
- **UUID como chave primária** — gerado diretamente pelo banco com `gen_random_uuid()`

### 🦅 Flyway (Migrações de Banco)

Gerenciador de **versionamento automático do schema** do banco de dados. Funciona como um "Git para o banco":

- Os scripts SQL ficam em `src/main/resources/db/migration/`
- Cada arquivo tem um prefixo de versão: `V1__`, `V2__`, etc.
- Ao subir a aplicação, o Flyway executa automaticamente qualquer script que ainda não foi aplicado
- **Você nunca precisa criar as tabelas manualmente!** O Flyway faz isso ao iniciar.

**Scripts existentes:**
| Script | O que cria |
|---|---|
| `V1__create_accounts_table.sql` | Tabela de contas correntes com constraints de saldo e status |
| `V2__create_transactions_table.sql` | Tabela de lançamentos com chave estrangeira para accounts |

### ⚡ Redis 7 (Cache)

Banco de dados em memória usado como **camada de cache** para evitar consultas desnecessárias ao PostgreSQL:

| Cache             | Chave         | TTL         | Finalidade                                            |
| ----------------- | ------------- | ----------- | ----------------------------------------------------- |
| `accounts`        | UUID da conta | 5 minutos   | Cache do objeto completo da conta                     |
| `account-balance` | UUID da conta | 30 segundos | Cache do saldo (TTL curto — dado financeiro sensível) |

Sempre que um depósito, saque ou transferência ocorre, o cache do saldo é **invalidado automaticamente** (`@CacheEvict`) para garantir consistência.

### 🐰 RabbitMQ 3.13 (Mensageria)

Broker de mensagens usado para **comunicação assíncrona entre microsserviços**. Sempre que o saldo de uma conta é alterado, um evento é publicado no RabbitMQ para que outros serviços do ecossistema LeoBanks possam reagir (ex: serviço de notificação, serviço de investimentos).

**Configuração do Exchange:**

```
Exchange: ledger.events.exchange (Topic)
│
├── Routing Key: ledger.balance.updated    → Queue: ledger.balance.updated.queue
└── Routing Key: ledger.transaction.rejected → Queue: ledger.transaction.rejected.queue
```

Cada fila tem uma **Dead Letter Exchange (DLX)** configurada para reprocessamento em caso de falha.

### 🗺️ MapStruct 1.6.2

Biblioteca de **mapeamento de objetos em tempo de compilação**. Converte entidades JPA (como `Account`) em DTOs de resposta (como `AccountResponse`) sem reflection em runtime — geração de código Java puro, sem overhead de performance.

### 📜 Lombok 1.18.34

Reduz boilerplate do Java, gerando automaticamente em tempo de compilação:

- `@Getter` — getters para todos os campos
- `@Builder` — padrão builder para construção de objetos
- `@RequiredArgsConstructor` — construtor com todos os campos `final` (injeção de dependência)
- `@Slf4j` — instância de logger já configurada

### 📖 SpringDoc OpenAPI 2.6.0 (Swagger)

Gera automaticamente a **documentação interativa da API** a partir das anotações do código (`@Operation`, `@ApiResponse`, `@Schema`). Disponível em:

- Swagger UI: `http://localhost:8081/api/swagger-ui.html`
- JSON da spec: `http://localhost:8081/api/v3/api-docs`

### 🩺 Spring Boot Actuator

Fornece endpoints de **monitoramento e saúde** da aplicação sem código adicional:

- `GET /api/actuator/health` — status da aplicação (UP/DOWN) e de cada dependência
- `GET /api/actuator/info` — informações da aplicação
- `GET /api/actuator/metrics` — métricas de performance (CPU, memória, tempo de resposta)

### 🐳 Docker + Docker Compose

Todo o ambiente de infraestrutura está containerizado:

| Container           | Imagem                            | Porta            |
| ------------------- | --------------------------------- | ---------------- |
| `leobanks-ledger`   | Build local (Dockerfile)          | `8081`           |
| `leobanks-postgres` | `postgres:16-alpine`              | `5432`           |
| `leobanks-redis`    | `redis:7-alpine`                  | `6379`           |
| `leobanks-rabbitmq` | `rabbitmq:3.13-management-alpine` | `5672` / `15672` |

O `Dockerfile` usa **multi-stage build**: a primeira etapa compila o projeto com Maven e a segunda copia apenas o `.jar` final para uma imagem JRE mínima (`eclipse-temurin:21-jre-alpine`), resultando em uma imagem de produção menor e mais segura. A aplicação roda com um **usuário não-root** (`ledger`) por segurança.

---

## 📂 Estrutura do Projeto

```
BackEndLedgerLeoBanks/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── src/
    └── main/
        ├── java/com/leobanksledger/
        │   ├── LedgerApplication.java         # Ponto de entrada Spring Boot
        │   ├── config/
        │   │   ├── JacksonConfig.java          # Serialização JSON (datas ISO-8601)
        │   │   ├── OpenApiConfig.java          # Metadados do Swagger
        │   │   ├── RabbitMQConfig.java         # Exchange, Queues, Bindings RabbitMQ
        │   │   └── RedisConfig.java            # CacheManager com TTLs configurados
        │   ├── controller/
        │   │   ├── AccountController.java      # POST, GET /v1/accounts
        │   │   └── TransactionController.java  # Depósito, Saque, Transferência, Extrato
        │   ├── domain/
        │   │   └── model/
        │   │       ├── Account.java            # Entidade conta (com regras de negócio)
        │   │       ├── Transaction.java        # Entidade lançamento (append-only)
        │   │       └── enums/
        │   │           ├── AccountStatus.java  # ACTIVE | BLOCKED | CLOSED
        │   │           └── TransactionType.java # DEPOSIT | WITHDRAWAL | TRANSFER_IN | TRANSFER_OUT
        │   ├── dto/
        │   │   ├── request/
        │   │   │   ├── CreateAccountRequest.java
        │   │   │   ├── DepositRequest.java
        │   │   │   ├── WithdrawalRequest.java
        │   │   │   └── TransferRequest.java
        │   │   └── response/
        │   │       ├── AccountResponse.java
        │   │       └── TransactionResponse.java
        │   ├── exception/
        │   │   ├── GlobalExceptionHandler.java    # @ControllerAdvice — captura e padroniza erros
        │   │   ├── AccountNotFoundException.java  # 404
        │   │   ├── AccountBlockedException.java   # 422
        │   │   ├── InsufficientFundsException.java # 422
        │   │   └── ErrorResponse.java             # Formato padrão de erro JSON
        │   ├── mapper/
        │   │   ├── AccountMapper.java          # Account → AccountResponse (MapStruct)
        │   │   └── TransactionMapper.java      # Transaction → TransactionResponse
        │   ├── repository/
        │   │   ├── AccountRepository.java      # Extends JpaRepository<Account, UUID>
        │   │   └── TransactionRepository.java  # findByAccountId (paginado)
        │   └── service/
        │       ├── AccountService.java         # Lógica de criação e gestão de contas
        │       ├── TransactionService.java     # Lógica de depósito, saque, transferência
        │       └── EventPublisherService.java  # Publicação de eventos no RabbitMQ
        └── resources/
            ├── application.yml                # Configuração da aplicação
            └── db/migration/
                ├── V1__create_accounts_table.sql
                └── V2__create_transactions_table.sql
```

---

## 🗄️ Modelos de Dados (Banco de Dados)

### Tabela `accounts`

| Coluna        | Tipo            | Descrição                                            |
| ------------- | --------------- | ---------------------------------------------------- |
| `id`          | `UUID`          | Identificador único da conta (PK, gerado pelo banco) |
| `customer_id` | `UUID`          | ID do cliente proprietário (vem de serviço externo)  |
| `balance`     | `NUMERIC(19,4)` | Saldo atual com 4 casas decimais de precisão         |
| `status`      | `VARCHAR(20)`   | `ACTIVE`, `BLOCKED` ou `CLOSED`                      |
| `created_at`  | `TIMESTAMPTZ`   | Data/hora de criação com timezone                    |

**Constraints:**

- `balance >= 0` — saldo nunca negativo, garantido a nível de banco
- `status` só aceita valores do enum definido

### Tabela `transactions`

| Coluna         | Tipo            | Descrição                                               |
| -------------- | --------------- | ------------------------------------------------------- |
| `id`           | `UUID`          | Identificador único do lançamento (PK)                  |
| `account_id`   | `UUID`          | FK para `accounts.id`                                   |
| `amount`       | `NUMERIC(19,4)` | Valor do lançamento (sempre positivo)                   |
| `type`         | `VARCHAR(30)`   | `DEPOSIT`, `WITHDRAWAL`, `TRANSFER_IN`, `TRANSFER_OUT`  |
| `timestamp`    | `TIMESTAMPTZ`   | Data/hora do lançamento                                 |
| `reference_id` | `VARCHAR(255)`  | ID externo de rastreabilidade (opcional, ex: chave PIX) |

> 📝 Os lançamentos são **append-only** — nunca são atualizados, apenas inseridos. Isso garante trilha de auditoria completa.

---

## 🌐 Endpoints da API

**Base URL:** `http://localhost:8081/api`

### Contas (`/v1/accounts`)

| Método  | Rota                                       | Descrição                   | Status de Sucesso |
| ------- | ------------------------------------------ | --------------------------- | ----------------- |
| `POST`  | `/v1/accounts`                             | Criar nova conta corrente   | `201 Created`     |
| `GET`   | `/v1/accounts/{id}`                        | Buscar conta por UUID       | `200 OK`          |
| `GET`   | `/v1/accounts?customerId={uuid}`           | Listar contas de um cliente | `200 OK`          |
| `PATCH` | `/v1/accounts/{id}/status?status={status}` | Alterar status da conta     | `200 OK`          |

### Transações (`/v1/accounts/{accountId}`)

| Método | Rota                          | Descrição                  | Status de Sucesso |
| ------ | ----------------------------- | -------------------------- | ----------------- |
| `POST` | `/v1/accounts/{id}/deposit`   | Realizar depósito          | `201 Created`     |
| `POST` | `/v1/accounts/{id}/withdraw`  | Realizar saque             | `201 Created`     |
| `POST` | `/v1/accounts/{id}/transfer`  | Transferência entre contas | `201 Created`     |
| `GET`  | `/v1/accounts/{id}/statement` | Extrato paginado           | `200 OK`          |

### Códigos de Erro

| Status HTTP                 | Quando ocorre                                               |
| --------------------------- | ----------------------------------------------------------- |
| `400 Bad Request`           | Dados inválidos (campo obrigatório ausente, valor negativo) |
| `404 Not Found`             | Conta não encontrada pelo UUID informado                    |
| `422 Unprocessable Entity`  | Saldo insuficiente ou conta bloqueada/fechada               |
| `500 Internal Server Error` | Erro inesperado — registrado no log com stack trace         |

---

## 📏 Regras de Negócio

As regras ficam na entidade de domínio (`Account.java`), **não** no Service — padrão **Rich Domain Model**:

### Depósito

1. Verifica se a conta existe
2. Chama `account.credit(amount)`:
   - Valida se a conta está `ACTIVE` (lança `AccountBlockedException` se não estiver)
   - Soma o valor ao saldo
3. Salva a conta atualizada
4. Registra o lançamento `DEPOSIT` na tabela `transactions`
5. Publica evento `BALANCE_UPDATED` no RabbitMQ
6. Invalida o cache do saldo (`@CacheEvict`)

### Saque

1. Verifica se a conta existe
2. Chama `account.debit(amount)`:
   - Valida se a conta está `ACTIVE`
   - Verifica se `balance >= amount` (lança `InsufficientFundsException` se não)
   - Subtrai o valor do saldo
3. Salva a conta atualizada
4. Registra o lançamento `WITHDRAWAL`
5. Publica evento e invalida cache

### Transferência

Operação **ACID** em uma única transação de banco:

1. Busca conta **de origem** e conta **de destino**
2. Debita da origem (`TRANSFER_OUT`)
3. Credita no destino (`TRANSFER_IN`)
4. Salva ambas as contas
5. Gera dois lançamentos (um para cada conta)
6. Publica eventos de ambas as contas

> Se qualquer etapa falhar (ex: saldo insuficiente), toda a transação é revertida automaticamente (`@Transactional`).

---

## 📨 Eventos de Mensageria (RabbitMQ)

### Evento: `BALANCE_UPDATED`

**Routing Key:** `ledger.balance.updated`  
**Fila:** `ledger.balance.updated.queue`

Publicado após cada depósito, saque ou transferência bem-sucedido.

**Payload:**

```json
{
  "accountId": "uuid-da-conta",
  "customerId": "uuid-do-cliente",
  "newBalance": 1250.0,
  "status": "ACTIVE"
}
```

**Painel de gerenciamento:** `http://localhost:15672` (usuário: `guest` / senha: `guest`)

---

## ⚡ Cache (Redis)

| Operação                | Efeito no Cache                                       |
| ----------------------- | ----------------------------------------------------- |
| `GET /v1/accounts/{id}` | Lê do cache (ou busca no banco e armazena — TTL 5min) |
| `POST .../deposit`      | Invalida `account-balance:{id}`                       |
| `POST .../withdraw`     | Invalida `account-balance:{id}`                       |
| `POST .../transfer`     | Invalida saldo de origem e destino                    |
| `PATCH .../status`      | Invalida cache do objeto da conta                     |

---

## 🚀 Como Rodar a Aplicação

### Pré-requisitos

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) instalado e rodando

### Subir tudo com Docker Compose

```bash
# Entre na pasta do projeto
cd BackEndLedgerLeoBanks

# Constrói e sobe todos os containers
docker compose up -d --build
```

Isso sobe automaticamente:

- ✅ PostgreSQL com o banco `ledger_db` criado
- ✅ Flyway roda e cria as tabelas `accounts` e `transactions`
- ✅ Redis pronto para cache
- ✅ RabbitMQ com exchange e filas configurados
- ✅ A aplicação Spring Boot na porta `8081`

### Verificar se subiu corretamente

```bash
# Ver status dos containers
docker compose ps

# Ver logs da aplicação em tempo real
docker compose logs -f ledger-service
```

### Parar os serviços

```bash
docker compose down
```

### Parar e apagar os dados (banco, cache)

```bash
docker compose down -v
```

---

## 🔧 Variáveis de Ambiente

| Variável                     | Padrão (local)                               | Descrição                    |
| ---------------------------- | -------------------------------------------- | ---------------------------- |
| `SPRING_DATASOURCE_URL`      | `jdbc:postgresql://localhost:5432/ledger_db` | URL de conexão do PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `ledger_user`                                | Usuário do banco             |
| `SPRING_DATASOURCE_PASSWORD` | `ledger_pass`                                | Senha do banco               |
| `SPRING_DATA_REDIS_HOST`     | `localhost`                                  | Host do Redis                |
| `SPRING_DATA_REDIS_PORT`     | `6379`                                       | Porta do Redis               |
| `SPRING_RABBITMQ_HOST`       | `localhost`                                  | Host do RabbitMQ             |
| `SPRING_RABBITMQ_PORT`       | `5672`                                       | Porta AMQP do RabbitMQ       |
| `SPRING_RABBITMQ_USERNAME`   | `guest`                                      | Usuário do RabbitMQ          |
| `SPRING_RABBITMQ_PASSWORD`   | `guest`                                      | Senha do RabbitMQ            |

---

## 📖 Documentação Interativa (Swagger)

Com a aplicação rodando, acesse:

👉 **`http://localhost:8081/api/swagger-ui.html`**

Você poderá visualizar e testar todos os endpoints diretamente pelo navegador, com exemplos de request/response documentados.

---

## 🩺 Monitoramento (Actuator)

| Endpoint     | URL                                          | Informação                         |
| ------------ | -------------------------------------------- | ---------------------------------- |
| Health Check | `http://localhost:8081/api/actuator/health`  | Status da aplicação e dependências |
| Info         | `http://localhost:8081/api/actuator/info`    | Informações gerais                 |
| Métricas     | `http://localhost:8081/api/actuator/metrics` | Métricas de performance            |

---

## 🧪 Testando com Postman

Um arquivo de collection do Postman já está disponível na raiz do projeto:

📁 **`LeoBanksLedger_Postman_Collection.json`**

### Como importar:

1. Abra o **Postman**
2. Clique em **Import**
3. Selecione o arquivo `LeoBanksLedger_Postman_Collection.json`
4. A collection **LeoBanks Ledger API** aparecerá com todas as rotas prontas

### Fluxo de teste sugerido:

1. **Criar Conta** (POST `/v1/accounts`) → guarde o `id` retornado
2. **Fazer um Depósito** (POST `.../deposit`) com `amount: 1000`
3. **Consultar a Conta** (GET `/v1/accounts/{id}`) → confira o saldo
4. **Fazer um Saque** (POST `.../withdraw`) com `amount: 200`
5. **Criar uma segunda Conta** e fazer uma **Transferência** entre elas
6. **Consultar o Extrato** (GET `.../statement`) para ver todos os lançamentos

> 💡 O `customerId` é um UUID qualquer que representa um cliente externo. Para testes, use: `a3f4c2d1-1234-5678-abcd-ef0123456789`

---

## 👤 Autor

**Leone** — Projeto LeoBanks  
Microsserviço construído com foco em **boas práticas de sistemas financeiros**: transações ACID, imutabilidade de lançamentos, cache inteligente e comunicação assíncrona.
