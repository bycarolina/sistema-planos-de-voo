
# Sistema de Gestão de Planos de Voo

Sistema backend desenvolvido em Java e Spring Boot para o gerenciamento de planos de voo, com validação de rotas, disponibilidade de aerovias, reservas de vagas em aeroportos e controle do ciclo de vida dos planos.

O projeto utiliza **arquitetura hexagonal (Ports and Adapters)**, separando as regras de negócio da infraestrutura e da API REST.

## Tecnologias

- Java 21
- Spring Boot 4.1.1
- Maven
- Spring Web
- Spring JDBC
- H2 Database
- Flyway
- JUnit 5
- Springdoc OpenAPI 3.0.0 e Swagger UI

## Arquitetura

O sistema está organizado em três camadas principais:

### Domínio (`domain`)

Contém as entidades, os objetos de valor e as regras de negócio, sem dependência do Spring.

Principais conceitos:

- Plano de voo
- Piloto
- Aeronave
- Aeroporto
- Aerovia
- Trecho
- Reserva de aerovia
- Reserva de vaga

Também contém os serviços responsáveis pela validação de percursos, validação operacional e cálculo de intervalos de reserva.

### Aplicação (`application`)

Implementa os casos de uso e define as portas de saída utilizadas para acessar a persistência.

Entre os serviços estão:

- Gerenciamento de planos de voo
- Validação de planos
- Consulta de disponibilidade
- Geração de reservas
- Aprovação de planos
- Cancelamento de planos

### Adaptadores (`adapters`)

Integram o sistema com tecnologias externas.

- `adapters/in/web`: controladores REST.
- `adapters/out/persistence`: persistência JDBC.
- `adapters/config`: configuração e integração dos serviços.

## Regras de negócio

### Planos de voo

Um plano de voo possui piloto, aeronave, aeroporto de origem, aeroporto de destino, data e horário de partida e um percurso formado por trechos.

O sistema permite criar, editar, validar, aprovar, abandonar e cancelar planos, respeitando as regras de cada situação.

### Percursos

Os trechos utilizam aerovias direcionais cadastradas.

O percurso deve ser contínuo, respeitar os aeroportos de origem e destino e terminar com pouso no destino.

O horário de chegada é calculado considerando a distância percorrida e a velocidade de cruzeiro da aeronave.

### Aeronaves

O sistema contempla aeronaves particulares, de passageiros e de carga.

As validações consideram características operacionais, como velocidade, autonomia e restrições de altitude.

A autonomia utiliza uma margem de segurança de 85%.

### Altitudes

As altitudes permitidas estão entre 25.000 e 35.000 pés, em intervalos de 1.000 pés.

Também são aplicadas restrições específicas conforme o tipo de aeronave.

### Reservas e conflitos

A aprovação de um plano reserva os recursos necessários para sua execução.

O sistema verifica conflitos de utilização de aerovias, considerando aerovia, altitude e intervalos de horário.

Também controla a ocupação de vagas nos aeroportos.

Uma tentativa de aprovação com recursos indisponíveis é recusada.

O cancelamento de um plano aprovado, quando permitido, libera suas reservas.

## Banco de dados

O projeto utiliza H2 com persistência em arquivo.

O banco é criado no diretório `data/`, que não deve ser versionado.

O Flyway gerencia a evolução do esquema:

- `V1__schema.sql`: criação das tabelas e restrições.
- `V2__dados_iniciais.sql`: dados de demonstração.
- `V3__ajustar_sequencias.sql`: ajuste dos identificadores automáticos após a carga inicial.

### Dados de demonstração

O banco é inicializado com:

- 4 aeroportos: POA, FLN, CWB e GRU.
- 8 aerovias direcionais.
- 6 pilotos.
- 6 aeronaves.
- 5 planos de voo previamente aprovados.

Os planos iniciais incluem reservas que permitem demonstrar consultas de disponibilidade e conflitos.

**Data de referência dos exemplos:** 20/11/2026.

## Como executar

### Pré-requisitos

- JDK 21
- Maven

### Iniciar a aplicação

Na raiz do projeto:

```bash
mvn spring-boot:run
```

A API estará disponível em:

```text
http://localhost:8080
```

Na primeira execução, o Flyway criará o esquema e carregará os dados iniciais.

Para encerrar o servidor, pressione `Ctrl + C`.

### Documentação interativa (Swagger UI)

Com a aplicação em execução, abra no navegador:

- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **Especificação OpenAPI (JSON):** http://localhost:8080/v3/api-docs

O Swagger UI permite consultar os endpoints e enviar requisições de teste diretamente pelo navegador. Para testar, expanda uma operação, clique em **Try it out**, preencha os parâmetros ou o corpo JSON e selecione **Execute**. Observe o código HTTP e o corpo da resposta.

**Atenção:** as operações POST e PUT modificam o banco H2 local; os dados persistem após reiniciar a aplicação.

### Compilar e executar os testes

```bash
mvn clean test
```

Para gerar o executável e iniciá-lo, como alternativa ao `mvn spring-boot:run`:

```bash
mvn clean package
java -jar target/sistema-planos-de-voo-0.0.1-SNAPSHOT.jar
```

## API REST

### Consultas

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/pilotos` | Lista os pilotos |
| GET | `/api/aeroportos` | Lista os aeroportos |
| GET | `/api/aerovias` | Lista as aerovias |
| GET | `/api/aeronaves` | Lista as aeronaves |
| GET | `/api/planos` | Lista os planos |
| GET | `/api/planos/{id}` | Consulta um plano |
| GET | `/api/planos/{id}/validacao` | Valida um plano |

### Operações com planos

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/planos` | Cria um plano |
| PUT | `/api/planos/{id}/trechos` | Define o percurso |
| POST | `/api/planos/{id}/aprovar` | Aprova um plano |
| POST | `/api/planos/{id}/cancelar` | Cancela um plano |
| POST | `/api/planos/{id}/abandonar` | Abandona um plano em edição |

### Exemplo: criar um plano

Requisição:

```http
POST /api/planos
Content-Type: application/json
```

Corpo:

```json
{
  "pilotoId": 6,
  "aeronavePrefixo": "PT-GHI",
  "origem": "FLN",
  "destino": "POA",
  "partida": "2026-11-20T15:00:00"
}
```

### Exemplo: definir o percurso

Requisição:

```http
PUT /api/planos/6/trechos
Content-Type: application/json
```

Corpo:

```json
[
  {
    "aerovia": "R8",
    "altitude": 30000,
    "entrada": "2026-11-20T15:00:00",
    "tipoPassagem": "POUSO",
    "vaga": 4,
    "permanenciaMinutos": 60
  }
]
```

O identificador `6` é ilustrativo e deve ser substituído pelo ID retornado na criação.

### Validar e aprovar

```http
GET /api/planos/6/validacao
```

Uma validação bem-sucedida retorna:

```json
{
  "erros": [],
  "valido": true
}
```

Para aprovar:

```http
POST /api/planos/6/aprovar
```

Se houver conflito de recursos, a API retorna HTTP `409 Conflict`.

## Testes automatizados

O projeto contém testes unitários para o domínio e os serviços de aplicação.

Para executar:

```bash
mvn test
```

Na última execução verificada:

- 51 testes executados.
- 0 falhas.
- 0 erros.
- 0 testes ignorados.
- BUILD SUCCESS.

## Cenário de demonstração

Foi verificado manualmente o seguinte fluxo pela API REST:

1. Criação de um plano em situação `EM_EDICAO`.
2. Cadastro de um trecho na aerovia R8.
3. Validação bem-sucedida.
4. Aprovação do plano.
5. Tentativa de aprovação de outro plano com conflito na mesma aerovia, altitude e horário.
6. Recusa da aprovação com HTTP `409 Conflict`.
7. Cancelamento do primeiro plano.
8. Liberação das reservas.
9. Nova validação bem-sucedida do segundo plano.
10. Aprovação do segundo plano.

Esse cenário demonstra a consistência das regras de disponibilidade, aprovação e cancelamento.

## Documentação complementar

- [Documentação da API](docs/api.md)
- [Roteiro de demonstração](docs/demonstracao.md)
- [Decisões arquiteturais](docs/decisoes-arquiteturais.md)
- [Diagramas C4](docs/c4/contexto.md)
- [Diagrama de classes](docs/uml/classes.md)

## Versionamento

O código-fonte é versionado com Git.

Os arquivos locais do banco H2, os artefatos de compilação e outros arquivos temporários não devem ser incluídos no repositório.
