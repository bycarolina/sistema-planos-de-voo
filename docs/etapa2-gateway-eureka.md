# Parte 2 - Etapa 2: Gateway e Registro de Serviços

## Objetivo

Introduzir o API Gateway e o servidor de registro Eureka,
mantendo as funcionalidades de negócio concentradas no backend
original e preservando sua arquitetura hexagonal.

## Aplicações e infraestrutura

| Aplicação | Porta | Responsabilidade |
| --- | --- | --- |
| API Gateway | 8765 | Encaminhamento das requisições externas |
| Naming Server | 8761 | Registro e descoberta de serviços |
| Backend | 8080 | Operações de negócio |
| PostgreSQL | 5432 | Persistência dos dados |

O PostgreSQL é executado em um container Docker.
As três aplicações Java são executadas como processos independentes.

## Registro e descoberta

O backend registra-se no Eureka com o nome lógico
planos-voo-backend.

O Gateway consulta o registro para localizar as instâncias
disponíveis e encaminha as requisições utilizando
lb://planos-voo-backend.

O Eureka não participa do transporte das requisições de negócio.

## Rotas explícitas

As seguintes rotas são encaminhadas ao backend:

- /api/aeronaves/**
- /api/aeroportos/**
- /api/aerovias/**
- /api/disponibilidade/**
- /api/pilotos/**
- /api/planos-voo/**

Os caminhos originais são preservados, sem necessidade de
reescrita. A publicação automática dos serviços registrados
no Eureka permanece desabilitada.

## Ambiente e compatibilidade

- Java 17 como versão-alvo, com execução testada em Java 21.
- Spring Boot 3.3.5.
- Spring Cloud 2023.0.3.
- PostgreSQL 16.

A implementação segue a organização do exemplo
ex6-currency-service-v3 da disciplina, com adaptações
necessárias às versões utilizadas no projeto.

Os endpoints administrativos do Gateway permanecem não expostos.

## Evidências dos testes automatizados

| Aplicação | Testes aprovados |
| --- | --- |
| Backend | 8 de 8 |
| Naming Server | 2 de 2 |
| API Gateway | 7 de 7 |
| Total | 17 de 17 |

Os testes do Gateway verificam encaminhamento, preservação
de caminhos, parâmetros, cabeçalhos e erros, balanceamento
entre instâncias simuladas, rotas explícitas, indisponibilidade,
recuperação, timeout e exposição administrativa.

## Evidências dos testes funcionais

Testes realizados em 28/11/2026:

- Registro do backend e do Gateway no Eureka.
- Consulta de aeroportos, aerovias, pilotos, aeronaves e planos.
- Validação de plano pelo Gateway.
- Consulta de disponibilidade da aerovia R8: HTTP 200.
- Consulta de disponibilidade de vagas em POA: HTTP 200.
- Consulta de aeroporto inexistente: HTTP 404, preservando
  a mensagem de erro do backend.
- Criação, consulta e abandono de um plano pelo Gateway.
- Interrupção e recuperação do backend.

### Plano utilizado no teste de escrita

- Identificador: 224159ae-1155-40e8-af60-f44f8d6aaa20.
- Piloto: PIL-003.
- Aeronave: PT-ABC.
- Origem: FLN.
- Destino: POA.
- Partida: 2026-12-15T16:00:00.
- Situação inicial: EM_EDICAO.
- Operação final: abandono.

### Indisponibilidade e recuperação

Após interromper o backend, foi observado inicialmente
um HTTP 500 durante a atualização da descoberta de serviços.

Após a atualização do registro, o Gateway retornou HTTP 503,
indicando ausência de instâncias disponíveis.

Com a reinicialização do backend, as consultas voltaram
a retornar HTTP 200, sem reiniciar o Gateway ou o Eureka.

### Inicialização do PostgreSQL

Durante os testes, foi identificada uma falha de inicialização
do backend causada pela indisponibilidade do PostgreSQL.

A sequência de execução deve verificar se o banco está
aceitando conexões antes de iniciar o backend.

## Limitações e pendências

- A autenticação, autorização e propriedade dos planos
  não foram identificadas na implementação anterior e
  precisam ser tratadas separadamente.
- O acesso direto ao backend continua disponível no ambiente
  local. O Gateway é o ponto de entrada da demonstração,
  mas não constitui uma barreira de segurança.
- O balanceamento entre múltiplas instâncias foi verificado
  por testes automatizados com servidores simulados.
- A inspeção administrativa de rotas em modo somente leitura
  do exemplo da disciplina não foi reproduzida.
- Os diagramas C4 foram atualizados em PlantUML, mas ainda
  não foram renderizados para conferência visual.

## Documentação relacionada

- C4 de contexto, contêineres e componentes.
- ADR-07: Registro e Descoberta de Serviços com Eureka.
- ADR-08: API Gateway com Rotas Explícitas.
- ADR-09: Compatibilidade de Versões e Exposição Administrativa.
