# hermes_utfpr

Trabalho Prático 3 — Spring Boot, REST e RabbitMQ (UTFPR).

**Alunos:** Carlos Kvasir Lima (RA 2554682) e David Marlon Pereira (RA 2523752).

API de solicitações de matrícula com **processamento assíncrono** via RabbitMQ
(instância CloudAMQP compartilhada, fornecida pelo professor).

## Fluxo

```mermaid
flowchart LR
    cliente([Cliente]) -->|POST /matriculas| api[MatriculaController<br/>+ MatriculaProducer]
    api -->|routing key RA.solicitadas| ex{{exchange<br/>matricula.direct}}
    ex --> q1[(aluno.RA.matriculas<br/>.solicitadas)]
    q1 --> sc[SolicitacaoConsumer<br/>valida ra, nome e curso]
    sc -->|routing key RA.resultado<br/>status SUCESSO ou FALHA| ex
    ex --> q2[(aluno.RA.matriculas<br/>.resultado)]
    q2 --> rc[ResultadoConsumer<br/>imprime no console]
```

No diagrama, `RA` é o Registro Acadêmico configurado em `app.rabbitmq.ra`.
A exchange aparece uma vez só, mas é a mesma nas duas passagens: o fluxo vai
dela para a fila de solicitações e volta a ela com o resultado.

Uma solicitação é **SUCESSO** somente se `ra`, `nome` e `curso` estiverem
preenchidos (não nulos nem em branco); caso contrário, **FALHA**.

## Requisitos

- Java 21 (ou Docker/Podman com Compose)
- Credenciais do CloudAMQP (URL `amqp://...` publicada no Moodle)

## Configuração

Toda a configuração está em `src/main/resources/application.yml`. Dois valores
podem vir de variáveis de ambiente:

| Variável         | Obrigatória | Descrição                                          |
|------------------|-------------|----------------------------------------------------|
| `CLOUDAMQP_URL`  | sim         | URL AMQP do CloudAMQP (contém a senha)            |
| `ALUNO_RA`       | não         | RA usado nos nomes das filas e routing keys (padrão: `2554682`) |

Os nomes das filas e routing keys são montados a partir do RA
(`app.rabbitmq.ra`). **A aplicação não cria exchange nem filas**: elas já
existem no CloudAMQP, criadas pelo professor.

## Como executar

### Com Docker Compose

```bash
cp .env.example .env        # preencha CLOUDAMQP_URL
docker compose up --build
```

### Localmente (Maven Wrapper)

```bash
mise use java@21.0.2        # ou qualquer JDK 21
export CLOUDAMQP_URL='amqp://usuario:senha@host.lmq.cloudamqp.com:5672/vhost'
./mvnw spring-boot:run
```

## Como testar

Sucesso:

```bash
curl -X POST localhost:8080/matriculas -H 'Content-Type: application/json' \
  -d '{"ra":"2554682","nome":"Carlos Kvasir Lima","curso":"Engenharia de Software"}'
```

Console: `Matrícula do aluno Carlos Kvasir Lima (RA: 2554682) processada com status SUCESSO.`

Falha (campo em branco):

```bash
curl -X POST localhost:8080/matriculas -H 'Content-Type: application/json' \
  -d '{"ra":"2554682","nome":"Carlos Kvasir Lima","curso":""}'
```

Console: `Matrícula do aluno Carlos Kvasir Lima (RA: 2554682) processada com status FALHA.`

O endpoint responde `202 Accepted` nos dois casos: a validação acontece depois,
no consumidor.

Testes automatizados:

```bash
./mvnw test
```

- **Testes unitários** não precisam de RabbitMQ nem de Docker.
- **`FluxoMatriculaIntegrationTest`** sobe um RabbitMQ real em container
  (Testcontainers) e percorre o fluxo completo: `POST /matriculas` → fila de
  solicitações → validação → fila de resultado → frase no console. Confere o JSON
  das mensagens em cada fila e a frase exata do enunciado, para SUCESSO e FALHA.
  Não usa o CloudAMQP: a exchange e as filas são declaradas só no teste, imitando
  o que o professor já criou. Sem Docker/Podman, esses testes são **ignorados**
  (aparecem como *skipped*) e o build continua verde.
- Com **Podman**, aponte o Testcontainers para o socket:
  `export DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock TESTCONTAINERS_RYUK_DISABLED=true`

## Relatório de entrega

O relatório para o professor está publicado em
<https://carloskvasir.github.io/hermes_utfpr/relatorio/relatorio.html>
(fonte: [`relatorio/relatorio.html`](relatorio/relatorio.html))
(arquivo único, com os prints embutidos; abra no navegador e use *Imprimir → Salvar como PDF*).
Os prints originais da execução estão em [`relatorio/print/`](relatorio/print).

## Estrutura

```
src/main/java/dev/kvasir/utfpr/enrollment
├── config/      RabbitConfig            conversor JSON das mensagens
├── dto/         SolicitacaoMatriculaDTO, ResultadoMatriculaDTO
├── producer/    MatriculaProducer       publica a solicitação
├── controller/  MatriculaController     POST /matriculas
└── consumer/    SolicitacaoConsumer     valida e publica o resultado
                 ResultadoConsumer       exibe o resultado no console
```

## Decisões técnicas

- **Spring Boot 4.2 / Jackson 3:** o conversor JSON é o
  `JacksonJsonMessageConverter`. O `Jackson2JsonMessageConverter` exige o
  Jackson 2, que o Spring Boot 4 não traz.
- **Sem declaração de filas no código:** evita `PRECONDITION_FAILED` e erros de
  permissão no CloudAMQP compartilhado.
- **Segredos fora do repositório:** a URL do CloudAMQP vem do ambiente; o `.env`
  é ignorado pelo git e só o `.env.example` é versionado.
