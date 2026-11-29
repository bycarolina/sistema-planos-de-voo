# Sistema de Gestão de Planos de Voo

Sistema desenvolvido em Java 17+, Spring Boot 3 e Spring Cloud, utilizando Arquitetura Hexagonal (Ports & Adapters), DDD e princípios SOLID.

## Arquitetura

| Aplicação | Responsabilidade | Porta |
| --- | --- | --- |
| API Gateway | Encaminhamento das requisições | 8765 |
| Naming Server | Registro e descoberta de serviços | 8761 |
| Gestão de Planos de Voo | Planos, pilotos, aeronaves, usuários e reservas | 8080 |
| Cadastro | Aeroportos, vagas cadastradas e aerovias | 8081 |
| PostgreSQL | Persistência dos dados | 5432 |

Os serviços de gestão e cadastro possuem bancos de dados e usuários de banco independentes, sem compartilhamento de entidades JPA ou relacionamentos entre bancos.

A gestão consulta os dados da malha aérea por HTTP, utilizando RestClient e descoberta de serviços pelo Eureka.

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

### 1. PostgreSQL

```powershell
docker compose up -d
docker exec planos-voo-db pg_isready -U pas_user -d planos_voo
```

A inicialização de um volume novo cria os bancos planos_voo e cadastro_voo, com usuários e permissões independentes.

Para volumes existentes que já passaram pela separação dos cadastros, o script de isolamento pode ser executado manualmente:

```powershell
Get-Content scripts/isolar-bancos.sql | docker exec -i planos-voo-db psql -U pas_user -d planos_voo -v ON_ERROR_STOP=1
```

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

### 5. API Gateway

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

### Exemplos de consulta

```powershell
curl.exe -i -u operador1:operador123 http://localhost:8765/api/aeroportos
curl.exe -i -u operador1:operador123 http://localhost:8765/api/aerovias
curl.exe -i -u operador1:operador123 http://localhost:8765/api/planos-voo
curl.exe -i -u operador1:operador123 http://localhost:8765/api/aeroportos/ZZZ
```

A consulta de um recurso inexistente retorna HTTP 404. A indisponibilidade do cadastro durante uma consulta remota retorna HTTP 503.

As chamadas HTTP entre os serviços possuem timeout de conexão de 1 segundo e de leitura de 5 segundos.

## Swagger

- Gestão: http://localhost:8080/swagger-ui.html
- Cadastro: http://localhost:8081/swagger-ui.html

## Testes

```powershell
mvn clean test
mvn -f naming-server/pom.xml clean test
mvn -f api-gateway/pom.xml clean test
mvn -f cadastro-service/pom.xml clean test
```

Os testes funcionais podem ser realizados pelo Swagger e pelo Gateway.

Para demonstrar a indisponibilidade do cadastro, interromper o serviço, consultar um plano de voo e verificar o retorno HTTP 503. Reiniciar o cadastro e aguardar a recuperação da comunicação.

## Encerramento

Interromper as aplicações Java com Ctrl+C e executar:

```powershell
docker compose stop
```

Os dados são preservados no volume do PostgreSQL.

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