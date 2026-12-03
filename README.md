# account-management

API REST de um banco digital: cadastro de contas, transferência de valores entre contas, consulta de extrato e notificação dos clientes após cada transferência concluída.

## Tecnologias

- Java 21
- Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA/Hibernate, Bean Validation)
- SQL Server 2022
- Flyway
- MapStruct e Lombok
- springdoc-openapi (Swagger)
- JUnit 5, Mockito, AssertJ, WireMock e H2 nos testes
- Docker e Docker Compose

## Como rodar

### Tudo com Docker Compose

Pré-requisito: Docker com o plugin Compose.

```bash
docker compose up --build
```

Sobem três containers:

| Serviço | Porta | Descrição |
|---|---|---|
| `app` | 8080 | A API |
| `sqlserver` | 1433 | Banco de dados |
| `wiremock` | 8089 | Simula o serviço externo de notificação |

A API só sobe depois que o SQL Server estar up (healthcheck). O Flyway cria as tabelas e cadastra dez contas na primeira execução.

- Swagger: http://localhost:8080/swagger-ui.html
- OpenAPI: http://localhost:8080/v3/api-docs

Se a porta 8080 do seu computador já estiver em uso, defina outra porta para a API com `APP_PORT`:

```bash
APP_PORT=8081 docker compose up --build
```

Para parar e remover os containers:

```bash
docker compose down
```

### Aplicação local, dependências no Docker

Pré-requisitos: Java 21 e Maven.

```bash
docker compose up -d sqlserver wiremock
mvn spring-boot:run
```

As configurações de porta, banco e da URL de notificação podem ser alteradas pelas variáveis `SERVER_PORT` (padrão 8080), `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` e `NOTIFICATION_URL`.

### Testes

```bash
mvn test
```

Os testes não dependem do Docker: o teste de integração usa H2 em memória (modo SQL Server) e os testes do cliente de notificação sobem um WireMock embutido.

## Contas pré-cadastradas

| id | Nome | Documento | Saldo |
|---|---|---|---|
| 1 | Maria Silva | 12345678901 | 5000.00 |
| 2 | João Souza | 23456789012 | 2500.00 |
| 3 | Ana Oliveira | 34567890123 | 1000.00 |
| 4 | Carlos Pereira | 45678901234 | 0.00 |
| 5 | Fernanda Costa | 67890123456 | 1500.75 |
| 6 | Rafael Almeida | 78901234567 | 320.40 |
| 7 | Juliana Martins | 89012345678 | 8000.00 |
| 8 | Bruno Carvalho | 90123456789 | 75.00 |
| 9 | Camila Rocha | 10987654321 | 0.00 |
| 10 | Tech Soluções Ltda | 11222333000181 | 25000.00 |

## Endpoints

| Método | Caminho | Descrição |
|---|---|---|
| POST | `/accounts` | Cadastra uma conta |
| GET | `/accounts/{id}` | Consulta uma conta e o saldo |
| GET | `/accounts` | Lista as contas (paginado) |
| POST | `/transfers` | Transfere valores entre duas contas |
| GET | `/accounts/{id}/transactions` | Extrato da conta (paginado, mais recentes primeiro) |

### Exemplos

Cadastrar uma conta:

```bash
curl -X POST http://localhost:8080/accounts \
  -H "Content-Type: application/json" \
  -d '{"name": "Pedro Lima", "document": "56789012345", "initialBalance": 300.00}'
```

Transferir:

```bash
curl -X POST http://localhost:8080/transfers \
  -H "Content-Type: application/json" \
  -d '{"sourceAccountId": 1, "targetAccountId": 2, "amount": 150.00}'
```

Consultar o extrato:

```bash
curl "http://localhost:8080/accounts/1/transactions?page=0&size=10"
```

No extrato, cada movimentação vem como `DEBIT` ou `CREDIT` em relação à conta consultada, junto com a conta do outro lado da transferência.

Para ver as notificações recebidas pelo WireMock:

```bash
curl http://localhost:8089/__admin/requests
```

### Respostas de erro

Todos os erros seguem o mesmo formato:

```json
{
  "timestamp": "2026-12-01T14:05:51.76",
  "status": 422,
  "error": "Unprocessable Content",
  "message": "Insufficient balance in account 4",
  "path": "/transfers",
  "fields": []
}
```

| Status | Quando |
|---|---|
| 400 | Campos inválidos (com a lista em `fields`) ou JSON malformado |
| 404 | Conta não encontrada |
| 409 | Não foi possível obter o lock da conta |
| 422 | Regra de negócio: saldo insuficiente, mesma conta, valor inválido, documento já cadastrado |

## Arquitetura

O projeto segue uma arquitetura hexagonal, mantendo a divisão em api (controllers), core (services) e adapter (repositório e notificação). O núcleo da aplicação não conhece JPA nem HTTP: ele depende apenas de interfaces (portas), e os adapters implementam essas interfaces.

```
br.com.romilson.accountmanagement
├── api
│   ├── controller    AccountController e TransferController
│   ├── dto           request e response (corpo das requisições e respostas)
│   ├── mapper        conversões entre DTO e modelo
│   ├── handler       GlobalExceptionHandler e error (ErrorResponse)
│   └── pagination    PageResponse (resposta paginada das listagens)
├── core
│   ├── model         Account, Transaction, Notification, command (account, transfer), context e enums
│   ├── rule          Rule<T>, RulePipeline<T> e as regras de transferência e de conta
│   ├── exception     exceções de negócio
│   ├── port          repository (AccountRepositoryPort, TransactionRepositoryPort) e notification (NotificationPort)
│   ├── lock          TransferAccountLocker
│   ├── service       AccountService, TransferService, StatementService, NotificationService
│   └── event         TransferCompletedEvent
├── adapter
│   ├── repository    entidades JPA, Spring Data e implementação das portas
│   └── notification  cliente HTTP do serviço de notificação
└── config            beans e configurações (regras, async, retry, RestClient, OpenAPI)
```

Fluxo de uma requisição: `Controller → Service → Port → Repository → JpaRepository`.

Optei por não usar casos de uso (UseCase) nem DDD completo (agregados, contextos delimitados, value objects). Usei apenas alguns conceitos táticos: `Account` é uma entidade com comportamento (`debit`, `credit`, `open`) e sem setters públicos, as regras são especificações isoladas (`Rule<T>`) e a transferência publica um evento de domínio. Os services orquestram o fluxo e a transação. A separação em portas já garante que trocar o banco ou o serviço de notificação não afeta o núcleo.

Os services usam `@Service` e `@Transactional` do Spring, e as portas usam `Page` e `Pageable` do Spring Data Commons (que não depende de JPA). Foi uma escolha pragmática para não reescrever o que o framework já oferece.

## Decisões de design

### Consistência em transferências concorrentes

A transferência roda em uma única transação. As duas contas são lidas com lock pessimista (`@Lock(PESSIMISTIC_WRITE)`), que no SQL Server vira `SELECT ... WITH (UPDLOCK, HOLDLOCK, ROWLOCK)`. Uma segunda transferência que envolva a mesma conta espera a primeira terminar, então o saldo é sempre lido já atualizado e nunca fica negativo.

Para evitar deadlock, o `TransferAccountLocker` bloqueia as contas sempre na mesma ordem, independentemente de qual é a origem e qual é o destino. O critério é o id da conta (a de id mais baixo primeiro), porque ele é único e todas as transferências chegam à mesma ordem. Assim, duas transferências cruzadas (A→B e B→A) ao mesmo tempo não ficam esperando uma pela outra.

Escolhi lock pessimista em vez de otimista (`@Version`) porque, num cenário de alta concorrência sobre a mesma conta, o otimista geraria muitas falhas e exigiria novas tentativas do cliente.

O `ConcurrentTransferIntegrationTest` valida isso com 20 threads: uma conta com saldo de 1000,00 recebe 20 transferências de 100,00 ao mesmo tempo, e exatamente 10 passam. Sem o lock, o teste falha.

### Notificação

O `TransferService` publica um `TransferCompletedEvent`. O `NotificationService` escuta esse evento com `@TransactionalEventListener(phase = AFTER_COMMIT)` e `@Async`:

- a notificação só é enviada se a transferência foi de fato gravada; se a transação for desfeita, nada é enviado;
- o envio acontece em outra thread, então não aumenta o tempo de resposta da transferência;
- são enviadas duas notificações, uma para quem enviou e outra para quem recebeu.

O `NotificationClient` chama o serviço externo com `RestClient`, com timeout de conexão e de leitura, e usa o `@Retryable` do Spring Framework 7: até 3 novas tentativas com espera crescente (500 ms, 1 s, 2 s). Só há nova tentativa para erro 5xx ou falha de conexão; um erro 4xx não muda ao tentar de novo. Se todas as tentativas falharem, o erro é registrado no log e a transferência continua válida.

### Identificação da conta

Além de ID, nome e saldo inicial, a conta tem o campo `document` (CPF com 11 dígitos ou CNPJ com 14), que usei como identificador natural para impedir o cadastro duplicado da mesma pessoa. A unicidade é garantida pela regra `UniqueDocumentRule`, que responde 422, e pela constraint `uk_account_document` no banco. O campo é obrigatório e validado apenas pelo formato.

### Banco de dados e migrations

O schema é versionado com Flyway (`src/main/resources/db/migration`) e o Hibernate apenas valida as entidades (`ddl-auto: validate`), sem alterar o banco. Nos testes, o H2 em modo SQL Server roda as mesmas migrations.

### Mapeamentos

O MapStruct faz as conversões entre DTO e modelo (no controller) e entre modelo e entidade JPA (no adapter de repositório). O modelo do core nunca é exposto diretamente na API nem anotado com JPA.

### Regras de negócio

As validações são regras pequenas que implementam `Rule<T>`, cada uma com uma única responsabilidade e lançando a exceção de negócio quando violada. Uma `RulePipeline<T>` executa as regras na ordem definida por `@Order`, e adicionar uma regra nova é criar uma classe, sem alterar o service. As pipelines são montadas em `RuleConfig`.

Na transferência há duas etapas: antes do lock rodam as regras que dependem só da requisição (valor positivo, contas diferentes), sem acessar o banco; depois do lock rodam as que dependem do estado das contas (saldo suficiente), quando o saldo lido é confiável. O cadastro de conta usa o mesmo mecanismo (documento único, saldo inicial não negativo).

Uma regra que precise ser desligada sem alterar código pode usar `@ConditionalOnProperty` e ser controlada pelo `application.yml`.

### Validação e erros

A entrada é validada com Bean Validation nos DTOs. As exceções de negócio recebem a mensagem de quem as lança, e o `GlobalExceptionHandler` converte cada tipo no status HTTP adequado, sempre no mesmo formato de resposta.
