# Nextera

**Connecting support. Simplifying operations.**

Plataforma de gerenciamento de chamados, diagnóstico técnico e priorização de atendimentos, com foco em fiscal e operações.

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791?logo=postgresql&logoColor=white)
![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)

## Sumário

- [Sobre o projeto](#sobre-o-projeto)
- [Status atual](#status-atual)
- [Arquitetura](#arquitetura)
- [Tecnologias](#tecnologias)
- [Modelo de domínio](#modelo-de-domínio)
- [Regras de negócio](#regras-de-negócio)
- [Fluxo planejado de diagnóstico](#fluxo-planejado-de-diagnóstico)
- [Como executar](#como-executar)
- [Testes](#testes)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Roadmap](#roadmap)
## Sobre o projeto

O Nextera conecta clientes e analistas de suporte em torno de **tickets**. Cada ticket tem prioridade, ciclo de vida controlado e histórico de auditoria. A prioridade considera a **gravidade do problema** e a **proximidade de obrigações fiscais** do cliente, de modo que chamados com prazo legal próximo sejam atendidos primeiro.

A plataforma também prevê **diagnósticos técnicos**: o cliente descreve um problema, o sistema o analisa e, quando necessário, um ticket é criado para atendimento humano.

O projeto tem dois objetivos: construir um backend sólido, testável e bem estruturado, e servir como portfólio de desenvolvimento backend com Java, Spring Boot, arquitetura de software, testes automatizados, bancos de dados, mensageria e segurança. As tecnologias são adicionadas conforme a necessidade de cada etapa, e não para aumentar a lista.

## Status atual

O projeto está em desenvolvimento incremental. A camada de domínio está concluída e a camada de aplicação está em andamento.

| Componente | Situação |
|---|---|
| Entidades de domínio (`Ticket`, `TicketHistorico`, `Cliente`, `Analista`, `ObrigacaoFiscal`, `Diagnostico`) | Implementado |
| Máquina de estados do ticket e do diagnóstico | Implementado |
| Cálculo de prioridade (`PriorizacaoTicketService`) | Implementado |
| Testes unitários do domínio | Implementado |
| Caso de uso `CriarCliente` (ports, service e testes com Mockito) | Implementado |
| Demais casos de uso da camada de aplicação | Em andamento |
| Persistência (JPA, repositórios, migrações Flyway) | Dependências configuradas, código pendente |
| API REST (controllers, DTOs, validação) | Planejado |
| Segurança (Spring Security e JWT) | Planejado |
| Processamento assíncrono (Redis Streams) | Planejado |
| Automação de operações (`AUTO_RESOLVIDO`) | Status previsto, regra pendente |

## Arquitetura

O Nextera é um **monólito modular** com **Arquitetura Hexagonal (Ports and Adapters)**. As regras de negócio ficam isoladas de frameworks e de tecnologias de infraestrutura.

```mermaid
flowchart LR
    INF["Infrastructure<br/>controllers, JPA, Redis<br/>(próxima fase)"] --> APP["Application<br/>casos de uso e ports"]
    APP --> DOM["Domain<br/>Java puro"]
```

As dependências apontam sempre para dentro: **Infrastructure → Application → Domain**. A infraestrutura implementa os contratos (ports) que a aplicação define, e o domínio não conhece ninguém.

| Camada | Responsabilidade | Regras |
|---|---|---|
| **Domain** | Entidades, enums, validações e serviços de domínio | Java puro: sem Spring, sem JPA, sem banco |
| **Application** | Casos de uso e ports (`port.in` e `port.out`) | Conhece o domínio, não depende de implementações de infraestrutura |
| **Infrastructure** | Controllers, DTOs, entidades JPA, repositórios, adapters, mappers e integrações | Ainda não implementada |

Decisões principais:

- **Ports de entrada** (`port.in`) expressam o que a aplicação oferece, com um por caso de uso.
- **Ports de saída** (`port.out`) expressam o que a aplicação precisa do mundo externo, agrupados por recurso (por exemplo, `ClienteRepositoryPort`).
- **Entidades de persistência separadas do domínio**: o modelo JPA será distinto do modelo de domínio, ligados por mappers.
- **Services de aplicação sem anotações do Spring**: o framework só entra na infraestrutura, e as dependências chegam por injeção no construtor.
## Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.2.0 |
| Build | Maven (com Maven Wrapper) |
| Banco de dados | PostgreSQL 16 |
| Persistência | Spring Data JPA |
| Migrações | Flyway |
| Cache e mensageria | Spring Data Redis (Redis Streams planejado) |
| Segurança | Spring Security (JWT planejado) |
| Validação | Bean Validation |
| Observabilidade | Spring Boot Actuator |
| Testes | JUnit 5, Mockito, Testcontainers |

## Modelo de domínio

### Entidades

| Classe | Responsabilidade |
|---|---|
| `Ticket` | Chamado de suporte. Controla status, prioridade, analista responsável, título, descrição e datas de criação e atualização. |
| `TicketHistorico` | Registro imutável de um evento do ticket, com valor anterior, valor atual, autor e tipo do autor. |
| `Cliente` | Quem abre os chamados. Possui nome, telefone e e-mail validados. |
| `Analista` | Quem atende os chamados. Possui nome, e-mail e telefone, e pode ser ativado e desativado. |
| `ObrigacaoFiscal` | Descrição, data de vencimento e tipo de uma obrigação fiscal do cliente. |
| `Diagnostico` | Solicitação de diagnóstico técnico, com ciclo de vida próprio, resultado, detalhes e vínculo opcional com um ticket. |

### Enums

| Enum | Valores |
|---|---|
| `TicketStatus` | `ABERTO`, `EM_ANDAMENTO`, `AGUARDANDO_CLIENTE`, `AGUARDANDO_ANALISTA`, `RESOLVIDO`, `AUTO_RESOLVIDO`, `FECHADO` |
| `TicketPrioridade` | `BAIXA`, `MEDIA`, `ALTA`, `CRITICA` |
| `GravidadeProblema` | `BAIXA`, `MEDIA`, `ALTA`, `CRITICA` |
| `TipoAutor` | `CLIENTE`, `ANALISTA`, `ADMINISTRADOR`, `SISTEMA` |
| `TipoEventoTicket` | `TICKET_CRIADO`, `STATUS_ALTERADO`, `PRIORIDADE_ALTERADA`, `TITULO_ALTERADO`, `DESCRICAO_ALTERADA`, `ANALISTA_ATRIBUIDO`, `ANALISTA_REMOVIDO`, `TICKET_RESOLVIDO`, `TICKET_FECHADO`, `AUTOMACAO_EXECUTADA` |
| `DiagnosticoStatus` | `RECEBIDO`, `EM_ANALISE`, `CONCLUIDO`, `FALHA` |
| `ResultadoDiagnostico` | Inclui `NECESSITA_ATENDIMENTO` e `ERRO_NAO_IDENTIFICADO` |

### Ciclo de vida do ticket

```mermaid
stateDiagram-v2
    [*] --> ABERTO
    ABERTO --> EM_ANDAMENTO: iniciarAtendimento()
    EM_ANDAMENTO --> AGUARDANDO_CLIENTE: aguardarCliente()
    EM_ANDAMENTO --> AGUARDANDO_ANALISTA: aguardarAnalista()
    AGUARDANDO_CLIENTE --> EM_ANDAMENTO: retomarAtendimento()
    AGUARDANDO_ANALISTA --> EM_ANDAMENTO: retomarAtendimento()
    EM_ANDAMENTO --> RESOLVIDO: resolver()
    RESOLVIDO --> FECHADO: fecharTicket()
    AUTO_RESOLVIDO --> FECHADO: fecharTicket()
    FECHADO --> [*]
```

`AUTO_RESOLVIDO` já é aceito pelas regras de fechamento, mas ainda não existe uma operação que leve um ticket até esse status. Ele está reservado para a futura automação.

### Ciclo de vida do diagnóstico

```mermaid
stateDiagram-v2
    [*] --> RECEBIDO
    RECEBIDO --> EM_ANALISE
    EM_ANALISE --> CONCLUIDO
    EM_ANALISE --> FALHA
    CONCLUIDO --> [*]
    FALHA --> [*]
```

## Regras de negócio

### Ticket

- Título, descrição, prioridade e cliente são obrigatórios na criação.
- Todo ticket nasce com status `ABERTO`.
- Só é possível iniciar o atendimento de um ticket `ABERTO`.
- Só é possível aguardar cliente, aguardar analista ou resolver a partir de `EM_ANDAMENTO`.
- Só é possível retomar o atendimento a partir de `AGUARDANDO_CLIENTE` ou `AGUARDANDO_ANALISTA`.
- Só é possível fechar um ticket `RESOLVIDO` ou `AUTO_RESOLVIDO`.
- Tickets `FECHADO`, `RESOLVIDO` ou `AUTO_RESOLVIDO` não podem ter título, descrição, prioridade ou analista alterados.
- Um ticket tem no máximo um analista. Para trocar, é preciso removê-lo primeiro.
- Alterar título, descrição ou prioridade para o mesmo valor atual é rejeitado.
### Histórico do ticket

- `ticketId`, `tipoEvento`, `descricao` e `tipoAutor` são obrigatórios.
- O `autorId` só pode ser nulo quando o autor é `SISTEMA`.
- Os registros são imutáveis (todos os campos são `final`). A garantia de imutabilidade no banco será tratada na infraestrutura.
### Cliente e analista

- Nome não pode ser nulo ou vazio.
- E-mail é obrigatório e deve ter formato válido.
- Um analista não pode ser ativado se já está ativo, nem desativado se já está inativo.
### Diagnóstico

- Não pode iniciar análise quando não está no estado adequado.
- Não pode ser concluído sem resultado.
- Uma falha precisa apresentar detalhes.
- Um ticket só pode ser vinculado após a conclusão do diagnóstico.
- Diagnósticos resolvidos automaticamente não podem gerar vínculo com ticket.
- Um diagnóstico não pode receber mais de um vínculo de ticket.
- Os resultados `NECESSITA_ATENDIMENTO` e `ERRO_NAO_IDENTIFICADO` permitem o vínculo com um ticket.
### Priorização

O `PriorizacaoTicketService` calcula a prioridade do ticket:

1. A gravidade do problema é convertida para a prioridade equivalente.
2. Se existe uma obrigação fiscal vencida ou com vencimento em até 3 dias, a prioridade sobe um nível.
3. A prioridade nunca passa de `CRITICA`.
| Gravidade | Sem prazo próximo | Com prazo fiscal próximo |
|---|---|---|
| `BAIXA` | `BAIXA` | `MEDIA` |
| `MEDIA` | `MEDIA` | `ALTA` |
| `ALTA` | `ALTA` | `CRITICA` |
| `CRITICA` | `CRITICA` | `CRITICA` |

## Fluxo planejado de diagnóstico

Esta é uma funcionalidade futura. O processamento assíncrono só será implementado depois que a camada de aplicação e a persistência estiverem prontas.

1. O cliente solicita um diagnóstico pela API.
2. A aplicação valida os dados e registra o diagnóstico.
3. A solicitação é encaminhada para processamento assíncrono.
4. Um worker realiza a análise e persiste o resultado.
5. Se o problema exigir intervenção humana, um ticket é criado ou vinculado.
6. O cliente consulta o andamento do diagnóstico.
   O endpoint de solicitação retornará `202 Accepted`, sem afirmar que o diagnóstico já foi concluído. A implementação deverá tratar ACK de mensagens, retry, Dead Letter Queue, idempotência, falhas e consistência entre banco e mensageria (avaliando o padrão Outbox).

## Como executar

### Pré-requisitos

- JDK 25
- Docker (necessário para os testes com Testcontainers e para rodar PostgreSQL e Redis localmente)
  O Maven não precisa estar instalado: o projeto inclui o Maven Wrapper.

### Clonar o repositório

```bash
git clone https://github.com/PedrorCastro/nextera.git
cd nextera/nextera
```

### Executar os testes

```bash
# Linux / macOS
./mvnw test
 
# Windows
mvnw.cmd test
```

### Executar a aplicação

Como a persistência ainda não foi implementada, a aplicação não expõe endpoints. O arquivo `src/main/resources/application.properties` contém apenas o nome da aplicação, e, como o projeto já inclui JPA, Flyway e Redis, é preciso configurar o banco para iniciar. Exemplo de propriedades (ajuste conforme seu ambiente):

```properties
spring.application.name=nextera
 
spring.datasource.url=jdbc:postgresql://localhost:5432/nextera
spring.datasource.username=nextera
spring.datasource.password=nextera
 
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

Para subir os serviços de apoio com Docker:

```bash
docker run -d --name nextera-postgres \
  -e POSTGRES_DB=nextera -e POSTGRES_USER=nextera -e POSTGRES_PASSWORD=nextera \
  -p 5432:5432 postgres:16
 
docker run -d --name nextera-redis -p 6379:6379 redis:7
```

> **Atenção:** nunca versione senhas reais. Use variáveis de ambiente ou perfis do Spring para credenciais fora do ambiente local.

```bash
# Linux / macOS
./mvnw spring-boot:run
 
# Windows
mvnw.cmd spring-boot:run
```

## Testes

Última execução: **92 testes, 0 falhas, 0 erros**.

| Teste | O que cobre |
|---|---|
| `TicketTest` | Transições de status e regras de alteração do ticket |
| `TicketHistoricoTest` | Validações e imutabilidade do histórico |
| `ClienteTest` | Validação dos dados do cliente |
| `AnalistaTest` | Validação de dados e ativação/desativação |
| `ObrigacaoFiscalTest` | Validações da obrigação fiscal |
| `DiagnosticoTest` | Validações, máquina de estados e regras de vínculo com ticket |
| `PriorizacaoTicketServiceTest` | Cálculo de prioridade com e sem prazo fiscal |
| `CriarClienteServiceTest` | Caso de uso `CriarCliente`, com o port de saída isolado por Mockito |
| `NexteraApplicationTests` | Carregamento do contexto Spring com Testcontainers |

Os testes de domínio e de aplicação são testes unitários e rodam sem Spring e sem infraestrutura externa. O `NexteraApplicationTests` usa Testcontainers e exige o Docker em execução.

## Estrutura do projeto

```text
nextera
├── README.md
├── .gitignore
└── nextera
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    └── src
        ├── main
        │   ├── java/com/nextera
        │   │   ├── NexteraApplication.java
        │   │   ├── application
        │   │   │   ├── port
        │   │   │   │   ├── in
        │   │   │   │   │   └── CriarClienteUseCase.java
        │   │   │   │   └── out
        │   │   │   │       └── ClienteRepositoryPort.java
        │   │   │   └── usecase
        │   │   │       └── CriarClienteService.java
        │   │   └── domain
        │   │       ├── enums
        │   │       │   ├── DiagnosticoStatus.java
        │   │       │   ├── GravidadeProblema.java
        │   │       │   ├── ResultadoDiagnostico.java
        │   │       │   ├── TicketPrioridade.java
        │   │       │   ├── TicketStatus.java
        │   │       │   ├── TipoAutor.java
        │   │       │   └── TipoEventoTicket.java
        │   │       ├── model
        │   │       │   ├── Analista.java
        │   │       │   ├── Cliente.java
        │   │       │   ├── Diagnostico.java
        │   │       │   ├── ObrigacaoFiscal.java
        │   │       │   ├── Ticket.java
        │   │       │   └── TicketHistorico.java
        │   │       └── service
        │   │           └── PriorizacaoTicketService.java
        │   └── resources
        │       └── application.properties
        └── test
            └── java/com/nextera
                ├── NexteraApplicationTests.java
                ├── TestNexteraApplication.java
                ├── TestcontainersConfiguration.java
                ├── application
                │   └── usecase
                └── domain
                    ├── model
                    └── service
```

## Roadmap

### Fase 1: Domain
- [x] Modelos, regras de negócio e validações
- [x] Serviço de domínio de priorização
- [x] Testes unitários
### Fase 2: Application
- [x] `CriarClienteUseCase`
- [ ] `CriarAnalistaUseCase`
- [ ] `CriarDiagnosticoUseCase`, `IniciarDiagnosticoUseCase`, `ConcluirDiagnosticoUseCase` e `RegistrarFalhaDiagnosticoUseCase`
- [ ] `VincularTicketUseCase`
- [ ] `CriarTicketUseCase`, `AtribuirAnalistaUseCase`, `AlterarStatusTicketUseCase` e `AlterarPrioridadeTicketUseCase`
- [ ] `ConsultarTicketsUseCase`
### Fase 3: Persistência
- [ ] Configuração do PostgreSQL e migrações com Flyway
- [ ] Entidades JPA, repositórios Spring Data e mappers
- [ ] Adapters dos ports de saída
- [ ] Testes de integração com Testcontainers
### Fase 4: API REST
- [ ] Controllers, DTOs e validação de requisições
- [ ] Tratamento global de exceções e paginação
- [ ] Documentação com OpenAPI e versionamento `/api/v1`
### Fase 5: Processamento assíncrono
- [ ] Redis Streams, produtores, consumidores e workers
- [ ] ACK, retry, Dead Letter Queue e idempotência
- [ ] Avaliação do padrão Outbox
### Fase 6: Segurança
- [ ] Autenticação com JWT
- [ ] Autorização por perfil e proteção dos endpoints
### Fase 7: Resiliência e observabilidade
- [ ] Logs estruturados, métricas e health checks
- [ ] Tratamento de falhas e resiliência das integrações
### Fase 8: Funcionalidades avançadas
- [ ] SSE, cache e base de erros conhecidos
- [ ] Diagnósticos determinísticos e automação de `AUTO_RESOLVIDO`
- [ ] Integração com LLMs, caso agregue valor real
### Fase 9: Entrega
- [ ] Docker Compose, diagramas e documentação final
- [ ] Pipeline de CI/CD
## Licença

Ainda não definida.
 
---

Desenvolvido por [Pedro Castro](https://github.com/PedrorCastro).
 