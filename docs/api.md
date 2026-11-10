
# Documentação da API REST

## Sistema de Gerenciamento de Planos de Voo

A aplicação disponibiliza uma API REST desenvolvida em Java com Spring Boot, com persistência em H2 e acesso aos dados por JDBC.

**URL base:** `http://localhost:8080/api`

As requisições que enviam dados utilizam `Content-Type: application/json`.

As datas e horas são representadas no formato ISO 8601, por exemplo `2026-11-20T15:00:00`.

## Documentação interativa com Swagger UI

Com o servidor iniciado, acesse **http://localhost:8080/swagger-ui/index.html**. A descrição OpenAPI em JSON está disponível em **http://localhost:8080/v3/api-docs**.

No Swagger UI, expanda a operação desejada, clique em **Try it out**, preencha os campos e clique em **Execute**. A interface mostra a URL solicitada, o código HTTP e a resposta da API. Operações de escrita modificam o banco local persistente.

O Swagger é uma interface de documentação e testes; não substitui a API REST nem representa um frontend de negócio.

## 1. Cadastros

### POST /api/aeroportos

Cadastra um aeroporto.

**Corpo da requisição:**

```json
{
  "codigo": "NVT",
  "nome": "Aeroporto Internacional de Navegantes",
  "quantidadeVagas": 12
}
```

**Resposta de sucesso:** HTTP 201, com código, nome e quantidade de vagas.

**Restrições:** código e nome obrigatórios, quantidade de vagas positiva e código não duplicado.

### POST /api/aerovias

Cadastra uma aerovia direcional entre dois aeroportos existentes.

**Corpo da requisição:**

```json
{
  "identificador": "R9",
  "origem": "FLN",
  "destino": "NVT",
  "distancia": 90
}
```

**Resposta de sucesso:** HTTP 201, com identificador, origem, destino e distância.

**Restrições:** identificador obrigatório e único, aeroportos existentes, origem diferente do destino e distância positiva.

A API não disponibiliza operações de atualização ou exclusão de aerovias.

### POST /api/pilotos

Cadastra um piloto. O identificador é gerado automaticamente pelo banco de dados.

**Corpo da requisição:**

```json
{
  "nome": "Mariana Souza"
}
```

**Exemplo de resposta:** HTTP 201.

```json
{
  "id": 7,
  "nome": "Mariana Souza"
}
```

O identificador retornado pode variar conforme os dados existentes.

### POST /api/aeronaves

Cadastra uma aeronave particular, de passageiros ou de carga.

**Aeronave particular:**

```json
{
  "prefixo": "PR-XYZ",
  "tipo": "PARTICULAR",
  "velocidadeCruzeiro": 350,
  "autonomia": 1500,
  "empresaManutencao": "Oficina AeroSul"
}
```

**Aeronave de passageiros:**

```json
{
  "prefixo": "PT-XYZ",
  "tipo": "PASSAGEIROS",
  "velocidadeCruzeiro": 800,
  "autonomia": 4500,
  "companhiaAerea": "Linhas Aereas Brasil",
  "capacidadePassageiros": 180
}
```

**Aeronave de carga:**

```json
{
  "prefixo": "PR-CGO",
  "tipo": "CARGA",
  "velocidadeCruzeiro": 700,
  "autonomia": 3800,
  "companhiaAerea": "Brasil Cargo",
  "capacidadeToneladas": 25.5
}
```

**Resposta de sucesso:** HTTP 201, com prefixo, tipo, velocidade de cruzeiro e autonomia.

**Restrições:** prefixo único, velocidade e autonomia positivas e campos específicos obrigatórios conforme o tipo.

## 2. Consultas de cadastros

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/pilotos` | Lista os pilotos cadastrados. |
| GET | `/api/aeroportos` | Lista os aeroportos cadastrados. |
| GET | `/api/aerovias` | Lista as aerovias cadastradas. |
| GET | `/api/aeronaves` | Lista as aeronaves cadastradas. |

As consultas retornam listas JSON. A consulta de aeronaves apresenta o tipo pelo nome da classe de domínio, como `AeronaveParticular`, `AeronavePassageiros` ou `AeronaveCarga`.

## 3. Gerenciamento de planos de voo

### POST /api/planos

Cria um plano de voo na situação `EM_EDICAO`.

**Corpo da requisição:**

```json
{
  "pilotoId": 1,
  "aeronavePrefixo": "PT-GHI",
  "origem": "FLN",
  "destino": "POA",
  "partida": "2026-11-21T15:00:00"
}
```

**Resposta de sucesso:** HTTP 201.

```json
{
  "id": 8,
  "situacao": "EM_EDICAO"
}
```

O ID retornado depende dos planos já cadastrados.

### PUT /api/planos/{id}/trechos

Substitui a lista de trechos de um plano em edição.

O corpo é um array JSON, e a ordem dos elementos determina a sequência do percurso.

**Exemplo com um trecho e pouso no destino:**

```json
[
  {
    "aerovia": "R8",
    "altitude": 30000,
    "entrada": "2026-11-21T15:00:00",
    "tipoPassagem": "POUSO",
    "vaga": 5,
    "permanenciaMinutos": 60
  }
]
```

**Exemplo de trecho sem pouso intermediário:**

```json
{
  "aerovia": "R4",
  "altitude": 30000,
  "entrada": "2026-11-21T10:00:00",
  "tipoPassagem": "SOBREVOO"
}
```

Esse objeto pode ser utilizado como elemento de um array de trechos.

Para `POUSO`, os campos `vaga` e `permanenciaMinutos` são obrigatórios.

**Resposta de sucesso:** HTTP 200.

```json
{
  "id": 8,
  "quantidadeTrechos": 1
}
```

### GET /api/planos/{id}/validacao

Valida as regras de percurso, operação e disponibilidade de recursos.

**Exemplo de resposta para um plano válido:**

```json
{
  "valido": true,
  "erros": []
}
```

**Exemplo de resposta para um plano inválido:**

```json
{
  "valido": false,
  "erros": [
    "Descrição do problema identificado."
  ]
}
```

A validação informa problemas, mas não aprova nem reserva recursos.

### POST /api/planos/{id}/aprovar

Aprova um plano válido e registra as reservas necessárias de aerovias e vagas.

**Resposta de sucesso:**

```json
{
  "id": 8,
  "situacao": "APROVADO"
}
```

A aprovação verifica novamente as condições necessárias, para evitar aprovar um plano com recursos indisponíveis.

### POST /api/planos/{id}/cancelar

Cancela um plano aprovado, respeitando as restrições de cancelamento, e libera suas reservas.

**Resposta de sucesso:**

```json
{
  "id": 8,
  "situacao": "CANCELADO"
}
```

O cancelamento utiliza a data e hora atual do servidor. Planos cuja partida já ocorreu não podem ser cancelados.

### POST /api/planos/{id}/abandonar

Abandona um plano que ainda está em edição.

**Resposta de sucesso:**

```json
{
  "id": 8,
  "situacao": "ABANDONADO"
}
```

## 4. Consulta de planos

### GET /api/planos

Lista todos os planos de voo.

Cada item contém:

- `id`
- `piloto`: nome do piloto
- `aeronave`: prefixo da aeronave
- `origem`: código do aeroporto
- `destino`: código do aeroporto
- `partida`: data e hora da partida
- `situacao`: situação atual
- `quantidadeTrechos`: número de trechos cadastrados

### GET /api/planos?situacao=APROVADO

Filtra os planos por situação.

Situações disponíveis:

- `EM_EDICAO`
- `APROVADO`
- `CANCELADO`
- `ABANDONADO`

O filtro não diferencia letras maiúsculas e minúsculas. Uma situação inválida retorna HTTP 400.

### GET /api/planos/{id}

Consulta os detalhes de um plano.

A resposta contém dois campos principais:

- `plano`: resumo do plano.
- `trechos`: lista ordenada de trechos com aerovia, altitude, entrada, chegada e tipo de passagem.

## 5. Consultas de disponibilidade

### GET /api/disponibilidade/aerovias

Consulta a ocupação das altitudes de uma aerovia durante um intervalo.

**Parâmetros:**

| Parâmetro | Tipo | Exemplo |
|---|---|---|
| `aerovia` | String | `R8` |
| `inicio` | Data/hora ISO 8601 | `2026-11-20T15:00:00` |
| `fim` | Data/hora ISO 8601 | `2026-11-20T16:00:00` |

**Exemplo:**

```text
GET /api/disponibilidade/aerovias?aerovia=R8&inicio=2026-11-20T15:00:00&fim=2026-11-20T16:00:00
```

A resposta identifica as altitudes disponíveis e ocupadas no intervalo.

As altitudes consideradas vão de 25.000 a 35.000 pés, em incrementos de 1.000 pés.

### GET /api/disponibilidade/vagas

Consulta a ocupação das vagas de estacionamento de um aeroporto.

**Parâmetros:**

| Parâmetro | Tipo | Exemplo |
|---|---|---|
| `aeroporto` | String | `POA` |
| `inicio` | Data/hora ISO 8601 | `2026-11-20T15:00:00` |
| `fim` | Data/hora ISO 8601 | `2026-11-20T17:00:00` |

**Exemplo:**

```text
GET /api/disponibilidade/vagas?aeroporto=POA&inicio=2026-11-20T15:00:00&fim=2026-11-20T17:00:00
```

A resposta apresenta as vagas disponíveis e ocupadas no período consultado.

## 6. Regras operacionais principais

### Altitudes por tipo de aeronave

| Tipo | Altitudes permitidas |
|---|---|
| Particular | 25.000 a 27.000 pés |
| Passageiros | 28.000 a 35.000 pés |
| Carga | 25.000 a 35.000 pés |

As altitudes são selecionadas em incrementos de 1.000 pés.

Aeronaves de carga devem operar entre 00:00 e 06:00, respeitando esse intervalo durante a utilização da aerovia.

### Autonomia

O planejamento considera uma margem de segurança de 15% da autonomia informada da aeronave.

Pousos permitem reiniciar a contagem de autonomia para a etapa seguinte. Sobrevoos não realizam reabastecimento.

### Reservas

- A ocupação de qualquer fração de uma hora consome o slot horário correspondente.
- Aerovias são reservadas por identificador, altitude e intervalo horário.
- Vagas são reservadas por aeroporto, número da vaga e intervalo horário.
- A aprovação registra as reservas.
- O cancelamento válido libera as reservas associadas.

### Ciclo de vida

```mermaid
stateDiagram-v2
    [*] --> EM_EDICAO
    EM_EDICAO --> APROVADO: Aprovar
    EM_EDICAO --> ABANDONADO: Abandonar
    APROVADO --> CANCELADO: Cancelar antes da partida
```

Planos aprovados, cancelados ou abandonados não podem voltar à edição.

## 7. Códigos HTTP

| Código | Significado |
|---|---|
| 200 | Operação ou consulta concluída com sucesso. |
| 201 | Recurso cadastrado ou plano criado. |
| 400 | Dados inválidos ou violação de uma regra de validação. |
| 404 | Recurso não encontrado nas operações que utilizam esse tratamento. |
| 409 | Conflito de estado, duplicidade ou indisponibilidade de recurso, quando sinalizado como conflito. |

As exceções tratadas centralmente retornam uma resposta JSON com `status`, `erro`, `mensagem` e `dataHora`.

## 8. Execução e testes

Na raiz do projeto, execute:

```powershell
mvn test
mvn spring-boot:run
```

Com a aplicação iniciada, utilize outro terminal para consultar os dados:

```powershell
$base = "http://localhost:8080/api"

Invoke-RestMethod "$base/aeroportos"
Invoke-RestMethod "$base/aerovias"
Invoke-RestMethod "$base/pilotos"
Invoke-RestMethod "$base/aeronaves"
Invoke-RestMethod "$base/planos"
```

Para consultar os planos aprovados:

```powershell
Invoke-RestMethod "$base/planos?situacao=APROVADO"
```

Para consultar a disponibilidade de uma aerovia:

```powershell
Invoke-RestMethod "$base/disponibilidade/aerovias?aerovia=R8&inicio=2026-11-20T15:00:00&fim=2026-11-20T16:00:00"
```

## 9. Dados iniciais

O banco é inicializado por migrações Flyway, incluindo aeroportos, aerovias, pilotos, aeronaves e planos aprovados de referência.

A data de referência dos planos iniciais é **20 de novembro de 2026**.

Os cadastros e planos criados posteriormente permanecem no banco H2 configurado em arquivo.
