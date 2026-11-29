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

## ADR-07: Registro e Descoberta de Serviços com Eureka
- **Decisão Adotada:** Introduzir um Naming Server independente, utilizando Spring Cloud Netflix Eureka. O backend e o API Gateway registram suas instâncias no servidor de registro.
- **Alternativas Consideradas:** Configuração estática de endereços e portas dos serviços.
- **Justificativa:** Permite descoberta dinâmica de instâncias e encaminhamento por nome lógico, seguindo o exemplo de microsserviços apresentado na disciplina.

## ADR-08: API Gateway com Rotas Explícitas
- **Decisão Adotada:** Utilizar Spring Cloud Gateway como ponto de entrada das operações de negócio, com rotas explícitas e encaminhamento por lb://planos-voo-backend.
- **Alternativas Consideradas:** Acesso direto ao backend ou publicação automática de todos os serviços registrados no Eureka.
- **Justificativa:** Centraliza o acesso externo, preserva os contratos REST existentes e permite evoluir a distribuição das operações entre microsserviços sem modificar os caminhos utilizados pelos clientes.
- **Consequências:** O Gateway depende da descoberta de instâncias disponíveis. A indisponibilidade do backend pode produzir erros durante a atualização do registro, retornando HTTP 503 quando não há instâncias disponíveis.

## ADR-09: Compatibilidade de Versões e Exposição Administrativa
- **Decisão Adotada:** Manter Java 17 como versão-alvo, Spring Boot 3.3.5 e Spring Cloud 2023.0.3, preservando o ambiente existente. Manter os endpoints administrativos do Gateway não expostos.
- **Alternativas Consideradas:** Atualizar o ambiente para as versões utilizadas no exemplo da disciplina ou implementar mecanismos adicionais de proteção dos endpoints administrativos.
- **Justificativa:** Preserva a compatibilidade do projeto e evita atualizações desnecessárias. A inspeção administrativa das rotas não constitui requisito obrigatório da Etapa 2.
- **Consequências:** Os testes do exemplo da disciplina foram adaptados às versões utilizadas no projeto. A inspeção administrativa de rotas em modo somente leitura não foi reproduzida.

## ADR-10: Autenticação e Controle de Acesso

- **Decisão Adotada:** Implementar autenticação com Spring Security e HTTP Basic, utilizando BCrypt para armazenar as senhas.
- **Funcionamento:** O sistema possui dois perfis: ADMIN e OPERADOR. O administrador pode cadastrar usuários, enquanto os operadores podem consultar e gerenciar seus próprios planos de voo.
- **Justificativa:** Controlar o acesso às operações do sistema e impedir que um operador consulte ou altere planos pertencentes a outro usuário.


## ADR-11: Extração do Serviço de Cadastro

- **Decisão Adotada:** Separar o cadastro de aeroportos e aerovias em um microsserviço independente, com banco de dados próprio.
- **Alternativas Consideradas:** Manter o cadastro no backend ou compartilhar as tabelas entre os serviços.
- **Justificativa:** Isolar as responsabilidades e a persistência dos serviços. A gestão mantém os planos e as reservas, consultando os dados da malha aérea por HTTP.

## ADR-12: Comunicação HTTP entre Serviços

- **Decisão Adotada:** Utilizar RestClient, interfaces HTTP e descoberta de serviços pelo Eureka. As consultas são realizadas por adaptadores de saída.
- **Justificativa:** Preservar a arquitetura hexagonal e distinguir recursos inexistentes (404) de falhas de comunicação (503).
- **Consequências:** As chamadas possuem limites de tempo de conexão e leitura. O cadastro consulta a gestão para autenticar usuários e disponibiliza uma credencial técnica restrita às consultas internas.

## ADR-13: Comunicação Assíncrona com RabbitMQ

- **Decisão Adotada:** Publicar eventos de aprovação por meio do RabbitMQ, utilizando exchanges e filas duráveis, mensagens persistentes e confirmação de publicação.
- **Alternativas Consideradas:** Comunicação HTTP síncrona ou publicação direta durante a aprovação.
- **Justificativa:** Desacoplar a gestão do registro histórico. A outbox armazena o evento na mesma transação da aprovação e permite recuperar publicações pendentes após falhas de comunicação.

## ADR-14: Registro Histórico e Idempotência

- **Decisão Adotada:** Armazenar os eventos de aprovação em um microsserviço com banco de dados independente.
- **Justificativa:** Preservar os dados existentes no momento da aprovação, sem reconstruir o histórico por consultas aos demais serviços.
- **Consequências:** O registro utiliza o identificador único do evento para impedir duplicações. O cancelamento de um plano não altera seu histórico de aprovação. Mensagens rejeitadas são encaminhadas à DLQ.
