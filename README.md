# Sistema de Gestão de Planos de Voo

Sistema desenvolvido em Java 17+, Spring Boot 3 e Spring Cloud, utilizando Arquitetura Hexagonal (Ports & Adapters), DDD e princípios SOLID.

## Arquitetura

| Aplicação | Responsabilidade | Porta |
| --- | --- | --- |
| API Gateway | Encaminhamento das requisições | 8765 |
| Naming Server | Registro e descoberta de serviços | 8761 |
| Gestão de Planos de Voo | Planos, pilotos, aeronaves, usuários e reservas | 8080 |
| Cadastro | Aeroportos, vagas cadastradas e aerovias | 8081 |
| Registro | Histórico de planos aprovados | 8082 |
| PostgreSQL | Persistência dos dados | 5432 |
| RabbitMQ | Comunicação assíncrona | 5672 |
| RabbitMQ Management | Painel de mensageria | 15672 |

Os serviços de gestão, cadastro e registro possuem bancos de dados e usuários de banco independentes, sem compartilhamento de entidades JPA ou relacionamentos entre bancos.

A gestão consulta os dados da malha aérea por HTTP, utilizando RestClient e descoberta de serviços pelo Eureka.

As aprovações são comunicadas ao registro por eventos JSON publicados no RabbitMQ. A outbox garante a recuperação de publicações pendentes, enquanto o registro mantém o histórico em seu próprio banco de dados.

### Organização dos serviços de negócio

- adapter.in.rest: controllers, DTOs e tratamento de exceções.
- adapter.out.persistence: adaptadores de persistência, entidades JPA, repositórios e mappers.
- application.port.in: contratos dos casos de uso.
- application.port.out: contratos de saída.
- application.usecase: implementação dos casos de uso.
- domain: entidades, objetos de valor e regras de negócio.
- infrastructure: configurações e inicialização dos dados.

A gestão também possui adaptadores de saída para comunicação HTTP e publicação de aprovações.

## Requisitos

- Java 17 ou superior.
- Maven.
- Docker com Docker Compose.

## Execução

Executar os comandos a partir da raiz do projeto.

### 1. PostgreSQL e RabbitMQ

```powershell
docker compose up -d
docker exec planos-voo-db pg_isready -U pas_user -d planos_voo
```

A inicialização de um volume novo cria os bancos planos_voo, cadastro_voo e registro_voo, com usuários e permissões independentes.

Para volumes existentes que já passaram pela separação dos cadastros, o script de isolamento pode ser executado manualmente:

```powershell
Get-Content scripts/isolar-bancos.sql | docker exec -i planos-voo-db psql -U pas_user -d planos_voo -v ON_ERROR_STOP=1
```

Painel do RabbitMQ: http://localhost:15672

Credenciais de demonstração: engsoft2 / engsoft2.

### 2. Naming Server

Em um terminal independente:

```powershell
mvn -f naming-server/pom.xml spring-boot:run
```

Painel do Eureka: http://localhost:8761

### 3. Cadastro

Em outro terminal:

```powershell
$env:CADASTRO_SERVICE_PASSWORD = "cadastro-interno-demo"
mvn -f cadastro-service/pom.xml spring-boot:run
```

Aguardar o registro do cadastro no Eureka.

### 4. Gestão de Planos de Voo

Em outro terminal:

```powershell
$env:CADASTRO_SERVICE_PASSWORD = "cadastro-interno-demo"
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

A senha técnica deve ser a mesma nos dois serviços.

### 5. Registro

Em outro terminal:

```powershell
mvn -f registro-service/pom.xml spring-boot:run
```

### 6. API Gateway

Em outro terminal:

```powershell
mvn -f api-gateway/pom.xml spring-boot:run
```

Aguardar o registro e a descoberta das instâncias.

## Dados de demonstração

Data de referência: 15/12/2026.

O cadastro inicializa automaticamente quatro aeroportos e oito aerovias, sem duplicar ou substituir registros existentes.

A gestão, com o perfil demo, inicializa:

- Três pilotos e três aeronaves.
- Quatro planos aprovados na data de referência, ocupando seis das oito aerovias.
- Um plano aprovado em data passada.
- Um plano em edição.
- Um plano cancelado.

Os planos aprovados durante a carga inicial geram eventos para o registro histórico.

Em bancos existentes anteriores à implementação da mensageria, os planos antigos não possuem eventos de aprovação. Esses registros não são reconstruídos com datas fictícias.

## Autenticação e controle de acesso

O sistema utiliza Spring Security, HTTP Basic e armazenamento de senhas com BCrypt.

Usuários de demonstração:

| Usuário | Senha | Perfil |
| --- | --- | --- |
| admin | admin123 | ADMIN |
| operador1 | operador123 | OPERADOR |
| operador2 | operador456 | OPERADOR |

O administrador realiza operações de cadastro. Os planos de voo são vinculados ao usuário responsável por sua criação.

A comunicação interna de consulta ao cadastro utiliza uma credencial técnica restrita a operações de leitura.

## API REST

O acesso às operações de negócio é realizado pelo Gateway, na porta 8765.

### Cadastro

| Método | Endpoint | Operação |
| --- | --- | --- |
| GET | /api/aeroportos | Listar aeroportos |
| POST | /api/aeroportos | Cadastrar aeroporto |
| GET | /api/aeroportos/{codigo} | Consultar aeroporto |
| GET | /api/aeroportos/{codigo}/vagas | Listar vagas cadastradas |
| GET | /api/aerovias | Listar e filtrar aerovias |
| POST | /api/aerovias | Cadastrar aerovia |
| GET | /api/aerovias/{identificador} | Consultar aerovia |

A listagem de aerovias permite filtrar pelos parâmetros origem e destino. As aerovias não podem ser alteradas ou removidas após o cadastro.

A ocupação das vagas e altitudes permanece sob responsabilidade da gestão.

### Gestão

- /api/planos-voo
- /api/pilotos
- /api/aeronaves
- /api/disponibilidade
- /api/usuarios-sistema

### Registro

| Método | Endpoint | Operação |
| --- | --- | --- |
| GET | /api/registros | Listar histórico de aprovações do usuário |
| GET | /api/registros/{planoId} | Consultar registro de um plano |

O histórico preserva os dados do momento da aprovação, inclusive após o cancelamento do plano.

### Exemplos de consulta

```powershell
curl.exe -i -u operador1:operador123 http://localhost:8765/api/aeroportos
curl.exe -i -u operador1:operador123 http://localhost:8765/api/aerovias
curl.exe -i -u operador1:operador123 http://localhost:8765/api/planos-voo
curl.exe -i -u operador1:operador123 http://localhost:8765/api/aeroportos/ZZZ
```

A consulta de um recurso inexistente retorna HTTP 404. A indisponibilidade do cadastro durante uma consulta remota retorna HTTP 503.

As chamadas HTTP entre os serviços possuem timeout de conexão de 1 segundo e de leitura de 5 segundos.

## Comunicação assíncrona

| Recurso | Nome |
| --- | --- |
| Exchange | planos.v1.aprovados |
| Fila | planos.v1.aprovados.registro |
| Dead Letter Exchange | planos.v1.dead |
| Dead Letter Queue | planos.v1.aprovados.registro.dlq |

Os eventos possuem identificador único, instante da aprovação, versão do contrato e os dados do plano aprovado.

A gestão armazena o evento na outbox durante a aprovação. O publicador verifica eventos pendentes periodicamente e confirma sua entrega ao RabbitMQ.

O registro consome os eventos, armazena o histórico e ignora eventos duplicados. A confirmação do consumo ocorre após a conclusão da gravação.

### Contrato do evento de aprovação

Formato JSON, versão 1:

| Campo | Conteúdo |
| --- | --- |
| eventId | Identificador único do evento (UUID) |
| occurredAt | Instante da aprovação em UTC |
| schemaVersion | Versão do contrato |
| planoId | Identificador do plano (UUID) |
| criador | Usuário responsável |
| pilotoId, pilotoNome | Identificação do piloto |
| aeronave | Identificação, categoria e características da aeronave |
| origemCodigo, destinoCodigo | Aeroportos do plano |
| dataHoraPartida | Partida prevista |
| trechos | Aerovias, altitudes, horários, pousos, sobrevoos, vagas, permanências e slots |

O identificador da mensagem AMQP corresponde ao eventId. O evento não contém credenciais ou senhas.

### Consistência eventual e recuperação

A aprovação, as reservas e a inclusão do evento na outbox pertencem à mesma transação local. Não existe transação distribuída entre os serviços.

O registro histórico pode ficar temporariamente atrasado em relação à aprovação. Caso o RabbitMQ esteja indisponível, o evento permanece na outbox para nova tentativa de publicação.

Caso o consumidor esteja indisponível, as mensagens permanecem na fila durável até sua retomada.

Mensagens rejeitadas são encaminhadas à DLQ para diagnóstico. Após identificar e corrigir a causa da falha, mensagens recuperáveis podem ser reenviadas manualmente, preservando o identificador original. O reenvio não é automático.

## Swagger

- Gestão: http://localhost:8080/swagger-ui.html
- Cadastro: http://localhost:8081/swagger-ui.html
- Registro: http://localhost:8082/swagger-ui.html

## Build

```powershell
mvn clean package
mvn -f naming-server/pom.xml clean package
mvn -f api-gateway/pom.xml clean package
mvn -f cadastro-service/pom.xml clean package
mvn -f registro-service/pom.xml clean package
```

## Testes

```powershell
mvn clean test
mvn -f naming-server/pom.xml clean test
mvn -f api-gateway/pom.xml clean test
mvn -f cadastro-service/pom.xml clean test
mvn -f registro-service/pom.xml clean test
```

Os testes funcionais podem ser realizados pelo Swagger e pelo Gateway.

Para demonstrar a indisponibilidade do cadastro, interromper o serviço, consultar um plano de voo e verificar o retorno HTTP 503. Reiniciar o cadastro e aguardar a recuperação da comunicação.

### Testes de mensageria

- Validar um plano sem aprová-lo e verificar que nenhum registro foi gerado.
- Tentar aprovar um plano com conflito e verificar que não foram efetivadas reservas nem gerado registro.
- Interromper o Registro, aprovar um plano e verificar a mensagem pendente na fila.
- Reiniciar o Registro e verificar o processamento da mensagem pendente.

- Aprovar um plano e consultar seu registro pelo Gateway.
- Reenviar o mesmo evento e verificar que não ocorre duplicação.
- Cancelar um plano aprovado e verificar a preservação do histórico.
- Interromper o RabbitMQ, aprovar um plano e verificar o evento pendente na outbox.
- Reiniciar o RabbitMQ e verificar a publicação e o registro automáticos.

```powershell
docker compose stop rabbitmq
docker compose start rabbitmq
```

## Encerramento

Interromper as aplicações Java com Ctrl+C e executar:

```powershell
docker compose stop
```

Os dados são preservados nos volumes do PostgreSQL e do RabbitMQ.

## Documentação

- Modelo de domínio: docs/uml/modelo_dominio.puml
- Diagramas C4: docs/c4/
- Decisões arquiteturais: docs/adr/decisoes-arquiteturais.md
- Etapa 1: docs/etapa1-preparacao-monolito.md
- Etapa 2: docs/etapa2-gateway-eureka.md

## Evolução para Microsserviços

### Etapa 1 - Preparação do monólito

Separação dos contratos de consulta da rede aérea e de comunicação das aprovações. Substituição dos relacionamentos JPA com o cadastro por identificadores.

### Etapa 2 - Gateway e Eureka

Introdução do API Gateway, registro e descoberta de serviços, com rotas explícitas.

### Etapa 3 - Serviço de Cadastro

Extração dos aeroportos e aerovias para um serviço independente. Comunicação HTTP entre gestão e cadastro, persistência isolada e tratamento de indisponibilidade.

### Etapa 4 - Serviço de Registro e Mensageria

Introdução do RabbitMQ e do microsserviço de registro histórico. Publicação recuperável por outbox transacional, consumo idempotente, persistência independente e consulta pelo Gateway.
