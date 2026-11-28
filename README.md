# Sistema de Gestão de Planos de Voo — Backend REST

Backend desenvolvido em **Java 17+** e **Spring Boot 3**, estruturado segundo **Arquitetura Hexagonal (Ports & Adapters)**, **Domain-Driven Design (DDD)** e princípios **SOLID**.

## Organização Arquitetural

```text
com.pas.planosvoo
├── adapter
│   ├── in.rest                  # Adaptador de entrada REST (controllers finos, DTOs, @RestControllerAdvice)
│   ├── out.messaging           # Adaptador de publicacao provisoria
│   └── out.persistence         # Adaptador de saída JPA (entities JPA, Spring repositories, mappers, adapters)
├── application
│   ├── dto                     # Objetos de entrada/saída dos casos de uso
│   ├── port
│   │   ├── in                  # Portas de entrada (interfaces dos Casos de Uso)
│   │   ├── out.cadastro        # Portas de consulta da rede aérea
│   │   ├── out.messaging       # Porta de comunicação das aprovações
│   │   └── out.persistence     # Portas de saída de persistência
│   └── usecase                 # Implementação transacional dos Casos de Uso
├── domain                      # Núcleo puro em Java (sem dependências de Spring ou JPA)
│   ├── model                   # Entidades de domínio (PlanoVoo, Aeronave*, Aeroporto, Aerovia, Piloto, Reservas)
│   ├── vo                      # Value Objects imutáveis (Trecho, SlotHorario)
│   ├── enums                   # Enumerações de domínio (SituacaoPlano, TipoPassagem)
│   ├── policy                  # Regras polimórficas por categoria de aeronave (Strategy / OCP)
│   ├── service                 # Serviços de domínio (ValidadorPlanoVooService, CalculadorSlotsService, AlocadorRecursosService)
│   └── exception               # Exceções de domínio
└── infrastructure              # Configuração de beans de domínio e carga inicial (DataSeeder)
```

## Data de Referência para Demonstração

- **Data de Referência:** `2026-12-15`
- Ao iniciar a aplicação com o banco vazio, o `DataSeeder` carrega automaticamente:
  - Os 4 aeroportos (`POA`, `FLN`, `CWB`, `GRU`) e as 8 aerovias (`R1` a `R8`);
  - 3 pilotos (`PIL-001`, `PIL-002`, `PIL-003`) e 3 aeronaves (`PT-ABC` Particular, `PR-PAX` Comercial Passageiros, `PR-CRG` Comercial Carga);
  - 4 planos **APROVADOS** na data de referência `2026-12-15`, ocupando **6 das 8 aerovias** (`R1`, `R2`, `R3`, `R4`, `R6`, `R7` — 75% de ocupação, superando o mínimo de 60%);
  - 1 plano **APROVADO** em data passada (`2026-01-10`) para demonstrar o bloqueio de cancelamento de voos já executados;
  - 1 plano **EM_EDICAO** (`FLN -> R8 -> POA` às `12:00` de `2026-12-15`) pronto para testes de validação, edição, aprovação ou abandono;
  - 1 plano **CANCELADO** para consulta histórica.

## Como Preparar e Executar

### 1. Subir o Banco de Dados PostgreSQL

Com o Docker Desktop em execução:

```powershell
docker compose up -d
docker exec planos-voo-db pg_isready -U pas_user -d planos_voo
```

Aguardar a mensagem `accepting connections` antes de iniciar o backend.

### 2. Executar os Testes Automatizados

```powershell
mvn clean test
mvn -f naming-server/pom.xml clean test
mvn -f api-gateway/pom.xml clean test
```

### 3. Iniciar o Naming Server

Em um terminal independente:

```powershell
mvn -f naming-server/pom.xml spring-boot:run
```

Painel do Eureka: http://localhost:8761

### 4. Iniciar o Backend

Em outro terminal:

```powershell
mvn spring-boot:run
```

### 5. Iniciar o API Gateway

Em outro terminal:

```powershell
mvn -f api-gateway/pom.xml spring-boot:run
```

Aguardar o registro e a descoberta das instâncias no Eureka.

### 6. Acessar o Sistema

| Aplicação | Porta |
| --- | --- |
| API Gateway | 8765 |
| Naming Server | 8761 |
| Backend | 8080 |
| PostgreSQL | 5432 |

O Gateway é o ponto de entrada das operações de negócio.

```powershell
curl.exe -i http://localhost:8765/api/aeroportos
curl.exe -i http://localhost:8765/api/aerovias
curl.exe -i http://localhost:8765/api/planos-voo
curl.exe -i http://localhost:8765/api/aeroportos/ZZZ
```

A última consulta deve retornar HTTP 404.

Para demonstrar indisponibilidade, interromper apenas o backend
e aguardar a atualização da descoberta de serviços.
O Gateway retorna HTTP 503 quando não há instâncias disponíveis.
Reiniciar o backend e verificar a recuperação.

### 7. Documentação Interativa da API

Disponível diretamente no backend para desenvolvimento:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

A demonstração das operações de negócio deve utilizar o Gateway.

### 8. Encerrar o Ambiente

Interromper Gateway, backend e Naming Server com Ctrl+C.

Depois executar:

```powershell
docker compose stop
```

Os dados do PostgreSQL são preservados no volume Docker.


## Documentação de Projeto e Arquitetura
- **Modelo de Domínio UML (PlantUML):** `docs/uml/modelo_dominio.puml`
- **Diagramas C4 (Contexto, Contêineres, Componentes):** `docs/c4/`
- **Registro de Decisões Arquiteturais (ADRs):** `docs/adr/decisoes-arquiteturais.md`

## Parte 2 - Etapa 1: Preparação para Microsserviços

O backend permanece monolítico, com contratos explícitos para
consulta da rede aérea e comunicação das aprovações.

Documentação da etapa: [Preparação do monólito](docs/etapa1-preparacao-monolito.md).

### Adequação de bancos existentes da Parte 1

Para bancos já inicializados na versão anterior, com o backend
parado e o PostgreSQL em execução, executar no PowerShell:

```powershell
Get-Content "scripts/desacoplar-rede-aerea.sql" | docker exec -i planos-voo-db psql -U pas_user -d planos_voo -v ON_ERROR_STOP=1
```

O script remove os relacionamentos de banco substituídos por
identificadores, sem excluir planos, cadastros ou reservas.

Para bancos novos, não é necessário executar o script.


## Parte 2 - Etapa 2: Gateway e Registro de Serviços

O sistema incorpora duas aplicações independentes:
API Gateway e Naming Server (Eureka).

As funcionalidades de negócio permanecem concentradas
no backend original.

Documentação da etapa: [Gateway e Eureka](docs/etapa2-gateway-eureka.md).

O acesso ao sistema é controlado pelo Spring Security. Administradores podem cadastrar usuários, enquanto operadores têm acesso apenas aos próprios planos de voo.
