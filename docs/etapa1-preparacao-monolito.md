# Parte 2 - Etapa 1: Preparar o monólito para a extração

## 1. Diagnóstico dos acoplamentos

A implementação da Parte 1 utiliza arquitetura hexagonal, DDD,
Spring Boot, Spring Data JPA e PostgreSQL.

Foram identificados os seguintes acoplamentos:

- CriarPlanoVooService consulta o cadastro de aeroportos.
- DefinirPercursoService consulta o cadastro de aerovias.
- ConsultarDisponibilidadeService consulta aeroportos, aerovias e reservas.
- GerenciarAeroportoService e GerenciarAeroviaService mantêm os cadastros.
- DataSeeder realiza a carga inicial dos cadastros.
- PlanoVooJpaEntity possuía relacionamentos JPA com os aeroportos de origem e destino.
- TrechoJpaEntity possuía relacionamento JPA com AeroviaJpaEntity.
- DominioPersistenceMapper dependia desses relacionamentos para reconstruir os planos.
- AprovarPlanoVooService concentrava a confirmação da aprovação, sem uma porta específica para comunicação.

## 2. Alterações implementadas

### Isolamento das consultas da rede aérea

Foram criadas as interfaces ConsultaAeroportoPort e ConsultaAeroviaPort
em application.port.out.cadastro.

Os casos de uso da gestão passaram a depender dessas interfaces.
Os adaptadores locais continuam atendendo às consultas por meio da
persistência existente.

Na Etapa 3, essas consultas serão atendidas por adaptadores HTTP.

### Desacoplamento da persistência

Os relacionamentos JPA entre planos, trechos e os cadastros da rede
aérea foram substituídos por referências através de identificadores:

- origem_codigo;
- destino_codigo;
- aerovia_id.

O modelo de domínio foi preservado. O mapper passou a reconstruir
os objetos utilizando as portas de consulta.

As reservas já utilizavam identificadores independentes dos
relacionamentos JPA com os cadastros.

Foi criado o script scripts/desacoplar-rede-aerea.sql para remover
as chaves estrangeiras correspondentes em bancos existentes,
preservando os registros.

### Limites transacionais

A aprovação permanece sob responsabilidade da gestão de planos.

AprovarPlanoVooService mantém a validação, a efetivação das reservas
e a alteração da situação do plano na mesma transação local.

CancelarPlanoVooService mantém a alteração da situação e a liberação
das reservas na mesma transação local.

Foram preservadas as anotações @Transactional e as restrições
UNIQUE das tabelas de reservas.

### Comunicação das aprovações

Foi criada a interface PublicarPlanoAprovadoPort no pacote
application.port.out.messaging.

A solicitação de publicação ocorre após a persistência do plano
aprovado, ainda dentro da transação do caso de uso.

O adaptador atual apenas registra a solicitação no log.

Na Etapa 4, será implementado um mecanismo de publicação recuperável
com RabbitMQ, associado à transação de aprovação.

## 3. Evidências dos testes

Testes executados em 28/11/2026:

- Maven: 8 testes aprovados, sem falhas, erros ou testes ignorados.
- Inicialização do backend com PostgreSQL.
- Consulta dos quatro aeroportos e das oito aerovias.
- Consulta dos sete planos da carga inicial.
- Criação de um novo plano de voo.
- Definição do percurso e validação.
- Aprovação e persistência das reservas.
- Cancelamento e liberação das reservas.

### Cenário funcional

Plano: 17eba0ba-9bfe-45ca-95aa-38adbe5214c7
Percurso: FLN - R8 - POA
Partida: 15/12/2026 às 16h
Altitude: 26000 pés
Vaga: POA, número 4
Permanência: 45 minutos

Após a aprovação, foram confirmadas no PostgreSQL:

- Uma reserva de aerovia no slot das 16h.
- Duas reservas de vaga nos slots das 16h e 17h.

Após o cancelamento, as consultas retornaram zero reservas
associadas ao plano, cuja situação foi confirmada como CANCELADO.

Os testes unitários também verificam a solicitação de publicação
na aprovação válida e sua ausência quando há conflito de reservas.

## 4. Decisões temporárias e evolução

- O acesso aos cadastros permanece local nesta etapa.
- O PostgreSQL e o JPA foram mantidos.
- O mapper utiliza @Lazy temporariamente para evitar dependência
  circular durante a preparação para extração.
- O script de adequação do banco é executado manualmente.
- O adaptador de publicação ainda não envia mensagens.
- A separação dos bancos e a comunicação distribuída serão
  implementadas nas etapas seguintes.
- A recuperação de mensagens e a entrega confiável serão
  implementadas na Etapa 4.
