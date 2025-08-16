# Microsserviços com Spring Cloud — Projeto do curso (Rocketseat)

Projeto desenvolvido por Lucas-Gardini durante a jornada “Microsserviços com Spring Cloud” da Rocketseat.

Curso: [Microsserviços com Spring Cloud — Rocketseat](https://app.rocketseat.com.br/journey/microsservicos-com-spring-cloud)

Este repositório contém uma arquitetura simples com três serviços Spring Boot, orquestrados via Docker Compose, demonstrando Config Server, Service Discovery (Eureka), comunicação entre serviços com OpenFeign, agendamentos, JPA/H2 e externalização de configuração.

## Arquitetura

-   service.main (Config Server + Eureka Server)

    -   Porta: 8888
    -   Funções: servidor de configuração via Git e servidor de descoberta Eureka.

-   service-tasks (Tasks API)

    -   Porta final via Config Server: 8081 (valor default local: 8881)
    -   Funções: CRUD básico (persistência em H2), leitura de config remota, endpoint de teste de config, job agendado e cliente Feign para notificação.

-   service-notification (Notification API)
    -   Porta final via Config Server: 8082 (valor default local: 8882)
    -   Funções: recebe solicitações de notificação de outros serviços.

Rede Docker: bridge `service-network`.

Diagrama (alto nível):

```text
[service.main]
	├─ Spring Cloud Config Server  (porta 8888, prefixo /config)
	└─ Eureka Server               (porta 8888, /eureka)

[service-tasks]
	├─ Importa config de service-main (/config)
	├─ Registra no Eureka
	├─ JPA + H2 + Scheduler
	└─ OpenFeign -> service-notification

[service-notification]
	├─ Importa config de service-main (/config)
	└─ Registra no Eureka
```

## Tecnologias

-   Java 21, Spring Boot 3.5.x
-   Spring Cloud 2025.0.0
-   Spring Cloud Config Server/Client
-   Netflix Eureka (Server/Client)
-   OpenFeign
-   Spring Data JPA + H2
-   Spring Scheduling
-   Maven, Docker/Docker Compose

## Serviços e endpoints

### 1) service.main (Config + Eureka)

Arquivo principal: `service.main/src/main/java/.../Application.java`

-   Habilita `@EnableConfigServer` e `@EnableEurekaServer`.
-   Config do servidor de configuração aponta para o repositório Git:
    -   `spring.cloud.config.server.git.uri=https://github.com/Lucas-Gardini/eureka-test-config-server.git`
    -   `spring.cloud.config.server.git.search-paths=config`

Observação: clientes acessam o Config Server pelo prefixo `/config` (ex.: `http://service-main:8888/config`).

### 2) service-tasks

Principais componentes:

-   `HelloWorldController`

    -   GET `/message` — retorna a propriedade externa `message` (via Config Server).

-   `TasksController`

    -   POST `/tasks/create`
    -   Body (JSON): `{ "title": string, "email": string, "dueDate": string-ISO }`
    -   Persiste em H2 e retorna a entidade criada.

-   `TasksEntity`, `TasksRepository` (JPA/H2)

    -   Tabela `tasks` com campos: id, title, email, dueDate, notified.
    -   Query customizada para buscar tarefas com prazo em até 1 dia e não notificadas.

-   `TasksService` + `TasksNotificationSchedule`

    -   Agendamento periódico (`@Scheduled(fixedRate = 60)`) que consulta tarefas próximas do prazo e chama o serviço de notificação via Feign.
    -   Observação: `fixedRate` está em milissegundos. Para rodar a cada minuto, ajuste para `60000`.

-   `NotificationClient` (OpenFeign)
    -   `@FeignClient(name = "service-notification")`
    -   POST `/notification` com `{ message, email }`.

### 3) service-notification

-   `NotificationController`
    -   POST `/notification` — simula envio de notificação e retorna 200 OK.

## Configurações remotas (Config Server)

Exemplos no diretório `config-server/` deste repo (para referência local):

-   `service-tasks.properties`

    -   `message="Hello World from Service One!"`
    -   `server.port=8081`

-   `service-notification.properties`
    -   `server.port=8082`

No ambiente Docker, os clientes importam `configserver:http://service-main:8888/config` e essas propriedades sobrescrevem `server.port` definido localmente.

## Como executar

Pré-requisitos: Docker e Docker Compose.

1. Subir tudo com Docker Compose

```powershell
docker compose up --build
```

Portas esperadas após subir:

-   Config/Eureka: http://localhost:8888
-   Tasks API: http://localhost:8081
-   Notification API: http://localhost:8082

Testes rápidos (opcional):

```powershell
# Mensagem configurada via Config Server
curl http://localhost:8081/message

# Criar tarefa
curl -X POST http://localhost:8081/tasks/create `
	-H "Content-Type: application/json" `
	-d '{"title":"Pagar contas","email":"user@example.com","dueDate":"2030-01-01T10:00:00"}'

# Enviar notificação diretamente
curl -X POST http://localhost:8082/notification `
	-H "Content-Type: application/json" `
	-d '{"message":"Teste","email":"user@example.com"}'
```

2. Rodar local (sem Docker)

-   Inicie `service.main` primeiro (porta 8888).
-   Depois inicie `service-notification` e `service-tasks` (eles importam config de `service-main`).
-   Acesse as mesmas URLs informadas acima (notando que, sem config remota, as portas padrões locais são 8881/8882).

## Troubleshooting

-   Healthcheck do service-main no Docker Compose

    -   O compose verifica `http://localhost:8888/actuator/health`. Adicione a dependência `spring-boot-starter-actuator` no `service.main` e habilite o endpoint de health ou altere o healthcheck para outro endpoint válido.
        -   Sem isso, o `depends_on: service_healthy` pode impedir que os demais serviços subam.

-   Mapeamento de porta do service-main

    -   No `docker-compose.yml`, o `service-main` está mapeado como `8080:8080`, porém a aplicação usa a porta `8888`. Ajuste para `8888:8888` para que o healthcheck e os clientes funcionem.

-   Scheduler muito frequente

    -   `@Scheduled(fixedRate = 60)` usa milissegundos. Para rodar a cada minuto, ajuste para `60000`.

-   H2 Console
    -   `service-tasks` expõe `/h2-console` (credenciais padrão em `application.properties`).

## O que foi praticado no curso

-   Criação de microsserviços independentes com Spring Boot.
-   Centralização de configuração com Spring Cloud Config Server (via Git).
-   Service Discovery com Netflix Eureka (server e clients).
-   Comunicação entre serviços com OpenFeign.
-   Agendamentos com `@EnableScheduling` e `@Scheduled`.
-   Persistência com Spring Data JPA e banco em memória H2.
-   Conteinerização com Docker e orquestração com Docker Compose.
