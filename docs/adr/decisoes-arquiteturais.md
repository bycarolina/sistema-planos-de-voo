# Registro de Decisões Arquiteturais (ADRs)

## ADR-01: Arquitetura Hexagonal (Ports & Adapters) com DDD e Inversão de Dependência (DIP)
- **Decisão Adotada:** Estruturar o backend separando explicitamente:
  - `adapter.in.rest` (controllers finos, DTOs e tratamento global de exceções);
  - `application.port.in` (interfaces dos casos de uso);
  - `application.usecase` (implementações transacionais dos casos de uso);
  - `application.port.out.persistence` (portas de saída de persistência);
  - `adapter.out.persistence` (adaptadores JPA, entidades relacionais e mappers);
  - `domain` (`model`, `vo`, `enums`, `policy`, `service`, `exception`) em Java puro sem dependências de frameworks.
- **Alternativas Consideradas:** Arquitetura clássica em 2 ou 3 camadas com acesso direto de controllers aos repositórios.
- **Justificativa:** Evita lógica de negócio nos controllers, isola o núcleo de domínio e facilita a evolução futura para microsserviços (Parte 2) pela simples substituição ou adição de adaptadores de entrada/saída (ex.: mensageria).

## ADR-02: Padrão Strategy (`RegraOperacaoAeronave`) para Categorias de Aeronaves
- **Decisão Adotada:** Isolar as restrições operacionais de cada categoria de aeronave por meio da interface `RegraOperacaoAeronave`, vinculada polimorficamente às subclasses de `Aeronave` em `domain.model`.
- **Alternativas Consideradas:** Estruturas condicionais (`if/switch`) centralizadas no `ValidadorPlanoVooService`.
- **Justificativa:** Atende ao princípio Aberto-Fechado (OCP), permitindo incorporar novas categorias ou regras complexas (faixas de altitude, janelas horárias, restrições combinadas) sem modificar o motor de validação existente.

## ADR-03: Persistência Relacional (PostgreSQL) com Constraints `UNIQUE` de Slot e Transações ACID
- **Decisão Adotada:** Utilizar PostgreSQL com controle transacional (`@Transactional(rollbackFor = Exception.class)`) nos casos de uso de aprovação e cancelamento, reforçado por restrições `UNIQUE` nas tabelas `reservas_aerovia` e `reservas_vaga`.
- **Alternativas Consideradas:** Persistência em memória/CSV ou bloqueios apenas em memória.
- **Justificativa:** Garante que a aprovação seja integral (zero reservas parciais em caso de falha ou concorrência) e que o estado dos planos e reservas sobreviva integralmente a reinicializações da aplicação.

## ADR-04: Materialização de Slots Horários Discretos nas Reservas
- **Decisão Adotada:** Persistir cada janela de 1 hora (`SlotHorario`) ocupada por um trecho ou pouso como um registro indexado em `reservas_aerovia` e `reservas_vaga`.
- **Alternativas Consideradas:** Armazenar apenas intervalos contínuos (`inicio`, `fim`) e verificar conflitos por consultas de sobreposição temporal.
- **Justificativa:** Como a especificação discretiza toda ocupação em slots alinhados à hora cheia, a materialização simplifica as consultas de disponibilidade, permite índices compostos únicos no banco e elimina ambiguidades de arredondamento de borda.

## ADR-05: Isolamento das Consultas da Rede Aérea
- **Decisão Adotada:** Introduzir ConsultaAeroportoPort e ConsultaAeroviaPort e substituir os relacionamentos JPA entre planos, trechos e cadastros por identificadores.
- **Alternativas Consideradas:** Manter os relacionamentos JPA ou substituir integralmente a tecnologia de persistência.
- **Justificativa:** Permite substituir as consultas locais por HTTP sem alterar as regras de negócio, preservando o JPA e a arquitetura hexagonal.

## ADR-06: Isolamento da Comunicação das Aprovações
- **Decisão Adotada:** Introduzir PublicarPlanoAprovadoPort e um adaptador local provisório.
- **Alternativas Consideradas:** Inserir a integração RabbitMQ diretamente no caso de uso.
- **Justificativa:** Isola a tecnologia de mensageria das regras de aprovação e permite evoluir para publicação recuperável na Etapa 4, mantendo a aprovação e as reservas na mesma unidade transacional local.
