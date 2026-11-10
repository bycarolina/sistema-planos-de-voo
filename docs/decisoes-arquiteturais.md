
# Decisões Arquiteturais

## Sistema de Gerenciamento de Planos de Voo

Este documento registra as principais decisões de arquitetura adotadas no desenvolvimento do sistema, suas justificativas e consequências.

## ADR-001 — Arquitetura em camadas com portas e adaptadores

**Status:** Aceita

**Contexto:** O sistema reúne regras de negócio relacionadas a rotas, autonomia, altitudes, horários, vagas e estados dos planos de voo. Essas regras precisam permanecer independentes dos detalhes de HTTP e banco de dados.

**Decisão:** Organizar o projeto em domínio, aplicação e adaptadores, utilizando interfaces de saída (`RepositoryPort`) para abstrair a persistência.

**Consequências:**
- Separação das responsabilidades entre regras de negócio, casos de uso e infraestrutura.
- Possibilidade de testar o domínio sem inicializar o Spring Boot.
- Menor acoplamento entre serviços e tecnologia de persistência.
- Necessidade de manter interfaces e adaptadores adicionais.

## ADR-002 — Java e Spring Boot para a API REST

**Status:** Aceita

**Contexto:** O projeto exige uma API para cadastro, consulta e gerenciamento de planos de voo.

**Decisão:** Utilizar Java com Spring Boot para expor endpoints REST e integrar os componentes da aplicação.

**Consequências:**
- Utilização de controladores REST para entrada de requisições.
- Injeção de dependências para composição dos serviços.
- Tratamento centralizado de erros HTTP.
- Necessidade de executar a aplicação em um ambiente Java compatível.

## ADR-003 — Persistência com JDBC e H2

**Status:** Aceita

**Contexto:** O sistema precisa manter cadastros, planos, trechos e reservas entre execuções, preservando os relacionamentos entre os dados.

**Decisão:** Utilizar Spring JDBC para acesso ao banco de dados H2 persistido em arquivo.

**Consequências:**
- Controle explícito das consultas e comandos SQL.
- Persistência local sem necessidade de um servidor de banco separado.
- Facilidade de execução e demonstração do projeto.
- Maior responsabilidade da aplicação pelo mapeamento entre tabelas e objetos.
- Possibilidade de substituir a implementação de persistência por meio das portas de saída.

## ADR-004 — Versionamento do banco com Flyway

**Status:** Aceita

**Contexto:** A estrutura do banco e os dados iniciais devem ser reproduzíveis em diferentes ambientes.

**Decisão:** Utilizar migrações SQL versionadas pelo Flyway para criar o esquema, inserir os dados iniciais e aplicar ajustes de sequência.

**Consequências:**
- Histórico das alterações estruturais do banco.
- Inicialização reproduzível a partir das migrações.
- Redução de alterações manuais no esquema.
- Necessidade de criar novas migrações para futuras modificações.

## ADR-005 — Estados explícitos para planos de voo

**Status:** Aceita

**Contexto:** Um plano de voo possui operações permitidas em determinados momentos de seu ciclo de vida. Alterações após aprovação poderiam comprometer as reservas de recursos.

**Decisão:** Representar os estados do plano por `SituacaoPlano` e concentrar as transições nas regras do domínio e nos casos de uso.

**Consequências:**
- Distinção entre planos em edição, aprovados, cancelados e abandonados.
- Restrições para impedir operações incompatíveis com a situação do plano.
- Maior previsibilidade do ciclo de vida.
- Necessidade de validar as transições antes de persistir mudanças.

## ADR-006 — Reservas por slots horários

**Status:** Aceita

**Contexto:** O sistema precisa identificar conflitos de utilização de altitudes em aerovias e vagas de estacionamento. A especificação determina que qualquer fração de hora utilizada ocupa o respectivo slot horário.

**Decisão:** Representar a ocupação por intervalos horários calculados pelo `CalculoSlotsService`, mantendo reservas de aerovias e vagas em estruturas de persistência próprias.

**Consequências:**
- Identificação de conflitos por recurso e intervalo.
- Tratamento uniforme de ocupações que começam ou terminam fora da hora cheia.
- Consultas de disponibilidade por período.
- Necessidade de considerar todos os slots abrangidos pela utilização de um recurso.

## ADR-007 — Aprovação transacional e liberação de reservas

**Status:** Aceita

**Contexto:** Aprovar um plano envolve modificar sua situação e registrar reservas. Uma falha durante essa operação não pode deixar reservas parciais ou um plano aprovado sem os recursos correspondentes.

**Decisão:** Coordenar a aprovação e o registro das reservas em uma operação transacional. O cancelamento deve liberar as reservas associadas ao plano.

**Consequências:**
- Preservação da consistência entre situação do plano e reservas.
- Redução do risco de gravações parciais.
- Necessidade de delimitar corretamente as transações.
- Dependência de persistência transacional para garantir atomicidade.

## ADR-008 — Separação das validações de percurso e operação

**Status:** Aceita

**Contexto:** A validade de um plano depende tanto da continuidade do trajeto quanto das características da aeronave e das restrições de operação.

**Decisão:** Separar as verificações entre `ValidacaoPercursoService`, `ValidacaoOperacionalService` e os serviços de disponibilidade.

**Consequências:**
- Regras mais fáceis de localizar e testar.
- Possibilidade de evoluir restrições operacionais sem reescrever a validação do percurso.
- Reutilização das verificações de disponibilidade durante a aprovação.
- Necessidade de coordenar os resultados das diferentes validações.

## ADR-009 — API sem interface gráfica

**Status:** Aceita

**Contexto:** O escopo do trabalho é a implementação de um backend, sem exigência de frontend.

**Decisão:** Disponibilizar as funcionalidades por endpoints HTTP com entrada e saída em JSON.

**Consequências:**
- Menor escopo de implementação.
- Possibilidade de testar com PowerShell, Postman ou outros clientes HTTP.
- Necessidade de documentar os endpoints e os formatos das requisições.

## ADR-010 — Documentação interativa com OpenAPI e Swagger UI

**Status:** Aceita

**Contexto:** O sistema disponibiliza endpoints REST com diferentes operações, parâmetros e corpos JSON. A equipe precisa consultar e testar a API durante o desenvolvimento e a apresentação, sem construir um frontend de negócio.

**Decisão:** Integrar Springdoc OpenAPI (`springdoc-openapi-starter-webmvc-ui`, versão 3.0.0) à aplicação Spring Boot, disponibilizando a especificação OpenAPI e a interface Swagger UI.

**Consequências:**
- Documentação interativa acessível em `/swagger-ui/index.html`.
- Especificação OpenAPI em `/v3/api-docs`.
- Possibilidade de executar requisições diretamente no navegador e inspecionar códigos HTTP e respostas.
- Manutenção do escopo de backend definido na ADR-009: Swagger UI é uma ferramenta de documentação e testes, não uma interface de negócio.
- Necessidade de manter a dependência Springdoc compatível com a versão do Spring Boot.
