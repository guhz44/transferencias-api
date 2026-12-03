# Transferências API

![CI](https://github.com/SEU_USUARIO/transferencias-api/actions/workflows/ci.yml/badge.svg)

> **Autor e desenvolvedor:** Gustavo Azevedo Oliveira.
>
> Projeto de desenvolvimento pessoal iniciado durante graduação e finalizado individualmente por Gustavo Azevedo Oliveira.

Microserviço de contas e transferências bancárias, feito para demonstrar boas práticas de engenharia:
Clean Code, SOLID, testes, resiliência, observabilidade e CI/CD.

**Stack:** Java 21, Spring Boot 3.3, Spring Data JPA (H2), Resilience4j, Micrometer/Actuator, springdoc (OpenAPI), JUnit 5 + Mockito, Docker, GitHub Actions.

## Como rodar

```bash
mvn spring-boot:run            # sobe em http://localhost:8080
mvn verify                     # testes unitários + integração
docker build -t transferencias-api . && docker run -p 8080:8080 transferencias-api
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Saúde e circuit breakers: http://localhost:8080/actuator/health
- Métricas Prometheus: http://localhost:8080/actuator/prometheus

## Exemplo de uso

```bash
# criar contas
curl -s -X POST localhost:8080/contas -H 'Content-Type: application/json' \
  -d '{"titular":"Ana","saldoInicial":100.00}'
curl -s -X POST localhost:8080/contas -H 'Content-Type: application/json' \
  -d '{"titular":"Beto","saldoInicial":0}'

# transferir (a mesma Idempotency-Key nao debita duas vezes)
curl -s -X POST localhost:8080/transferencias \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: abc-123' \
  -d '{"origemId":"<ID_ANA>","destinoId":"<ID_BETO>","valor":40.00}'

# extrato
curl -s localhost:8080/contas/<ID_ANA>/extrato
```

| Método | Rota | Descrição |
|---|---|---|
| POST | `/contas` | Cria conta |
| GET | `/contas/{id}` | Consulta saldo |
| GET | `/contas/{id}/extrato` | Lista movimentações |
| POST | `/transferencias` | Transfere (header `Idempotency-Key` obrigatório). 201 na criação, 200 se repetida, 422 em regra de negócio |

## Arquitetura

```mermaid
flowchart LR
    C[Cliente] --> CT[Controllers]
    CT --> TS[TransferenciaService]
    TS -->|1. idempotência| R[(Repositórios / DB)]
    TS -->|2. análise| AF[AntifraudeClient<br/>Retry + CircuitBreaker + Fallback]
    TS -->|3. transação| RT[RealizadorTransferencia]
    RT --> R
```

Camadas: `web` (controllers, DTOs, erros) → `service` (casos de uso) → `repository` → `domain`. As dependências apontam para dentro; o antifraude é uma interface (porta), então o cliente simulado pode ser trocado por um HTTP real sem tocar no caso de uso.

## Decisões técnicas

- **Idempotência:** `Idempotency-Key` com unique constraint no banco. Requisição repetida devolve o resultado original; se duas chegarem ao mesmo tempo, a constraint garante um único débito e a perdedora devolve o resultado da vencedora.
- **Consistência:** débito, crédito e registros ocorrem em uma única transação. As contas são travadas (lock pessimista) em ordem de id, evitando lost update e deadlock em transferências cruzadas.
- **Dinheiro:** `BigDecimal` com escala 2, nunca `double`.
- **Resiliência:** a chamada ao antifraude tem retry (3 tentativas), circuit breaker e fallback. Com o antifraude fora, o fallback degrada de forma controlada: aprova só valores até R$ 5.000 e nega acima disso (falha segura para valores altos). A chamada externa fica **fora** da transação do banco, para não segurar locks enquanto espera um serviço lento.
- **Observabilidade:** `X-Correlation-Id` propagado para o MDC e para o log; métricas via Micrometer/Prometheus; estado dos circuit breakers no `/actuator/health`.
- **Erros:** respostas padronizadas em RFC 7807 (`ProblemDetail`).

Para testar o fallback: `ANTIFRAUDE_SIMULAR_FALHA=true mvn spring-boot:run`.

## Testes

- Unitários (Mockito): regras do caso de uso, idempotência, saldo, fallback.
- Integração (`@SpringBootTest` + MockMvc): fluxo completo, idempotência ponta a ponta, 400/404/422.

## O que eu faria com mais tempo

- Postgres + Flyway no lugar do H2 e `ddl-auto`; Testcontainers nos testes de integração.
- Padrão **outbox** + SQS/SNS para publicar o evento `TransferenciaRealizada` de forma confiável.
- Logs em JSON, tracing distribuído (OpenTelemetry) e dashboards/alertas.
- Autenticação (OAuth2/JWT) e rate limiting.
- Deploy na AWS (ECR + ECS Fargate) via Terraform, com pipeline autenticando por OIDC.
- Estratégia de tarifas (Strategy pattern) por tipo de conta.
