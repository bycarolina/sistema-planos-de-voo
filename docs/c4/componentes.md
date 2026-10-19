
# C4 — Nível 3: Diagrama de Componentes

## Sistema de Gerenciamento de Planos de Voo

Este diagrama detalha os principais componentes internos da aplicação Spring Boot, seguindo a organização em camadas e os princípios da arquitetura hexagonal.

```mermaid
flowchart TB
    Usuario["Operador / Cliente HTTP"]

    subgraph API["Aplicação Spring Boot — API REST"]
        direction TB

        subgraph Entrada["Adaptadores de entrada — REST"]
            Cadastro["CadastroController"]
            Consulta["ConsultaController"]
            Plano["PlanoController"]
            Disponibilidade["DisponibilidadeController"]
            Erros["TratamentoErrosController"]
        end

        subgraph Aplicacao["Camada de aplicação — Casos de uso"]
            Gerenciar["GerenciarPlanoService"]
            Validar["ValidarPlanoService"]
            Aprovar["AprovarPlanoService"]
            Cancelar["CancelarPlanoService"]
            Consultar["ConsultarDisponibilidadeService"]
            Reservar["GerarReservasService"]
        end

        subgraph Dominio["Domínio — Regras de negócio"]
            Percurso["ValidacaoPercursoService"]
            Operacional["ValidacaoOperacionalService"]
            Slots["CalculoSlotsService"]
            Modelos["Entidades de domínio<br/>PlanoDeVoo, Trecho, Pouso,<br/>Piloto, Aeronave, Aeroporto e Aerovia"]
        end

        subgraph Saida["Portas e adaptadores de saída"]
            Portas["Interfaces RepositoryPort"]
            JDBC["Adaptadores JDBC"]
            Transacao["TransacaoPlanoAdapter"]
        end
    end

    Banco[("Banco de dados H2<br/>Flyway")]

    Usuario --> Entrada

    Cadastro --> Portas
    Consulta --> Portas
    Plano --> Gerenciar
    Plano --> Validar
    Plano --> Aprovar
    Plano --> Cancelar
    Disponibilidade --> Consultar

    Gerenciar --> Modelos
    Gerenciar --> Portas
    Validar --> Percurso
    Validar --> Operacional
    Validar --> Consultar
    Aprovar --> Consultar
    Aprovar --> Reservar
    Aprovar --> Transacao
    Cancelar --> Transacao
    Cancelar --> Portas

    Consultar --> Slots
    Consultar --> Portas
    Reservar --> Slots
    Reservar --> Portas
    Percurso --> Modelos
    Operacional --> Modelos

    Portas --> JDBC
    JDBC --> Banco
    Transacao --> JDBC

    classDef entrada fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef aplicacao fill:#e9d5ff,stroke:#7e22ce,color:#3b0764
    classDef dominio fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef persistencia fill:#fef3c7,stroke:#d97706,color:#78350f

    class Cadastro,Consulta,Plano,Disponibilidade,Erros entrada
    class Gerenciar,Validar,Aprovar,Cancelar,Consultar,Reservar aplicacao
    class Percurso,Operacional,Slots,Modelos dominio
    class Portas,JDBC,Transacao,Banco persistencia
```

## Responsabilidades dos componentes

| Componente | Responsabilidade |
|---|---|
| CadastroController | Receber requisições de cadastro de aeroportos, aerovias, pilotos e aeronaves. |
| ConsultaController | Disponibilizar consultas das entidades e dos planos de voo. |
| PlanoController | Expor operações de criação, edição, validação, aprovação, cancelamento e abandono de planos. |
| DisponibilidadeController | Consultar a disponibilidade de altitudes e vagas em intervalos informados. |
| TratamentoErrosController | Padronizar respostas para erros de validação, recursos inexistentes e conflitos. |
| GerenciarPlanoService | Coordenar a criação e as alterações permitidas em planos de voo. |
| ValidarPlanoService | Coordenar a validação do percurso e das regras operacionais. |
| AprovarPlanoService | Coordenar a aprovação e a reserva dos recursos necessários. |
| CancelarPlanoService | Coordenar o cancelamento e a liberação de reservas. |
| ConsultarDisponibilidadeService | Verificar conflitos entre reservas de aerovias e vagas. |
| GerarReservasService | Produzir as reservas correspondentes aos trechos e pousos. |
| ValidacaoPercursoService | Validar a continuidade e a coerência do percurso. |
| ValidacaoOperacionalService | Aplicar restrições operacionais das aeronaves e dos voos. |
| CalculoSlotsService | Calcular os intervalos horários ocupados por recursos. |
| RepositoryPort | Definir contratos de persistência independentes da implementação JDBC. |
| Adaptadores JDBC | Implementar as consultas e gravações no banco de dados H2. |
| TransacaoPlanoAdapter | Delimitar operações transacionais relacionadas aos planos. |

## Organização arquitetural

A aplicação utiliza uma arquitetura inspirada no modelo hexagonal, com separação entre domínio, aplicação e infraestrutura.

Os controladores REST recebem as requisições HTTP e delegam operações aos casos de uso ou às portas de consulta e cadastro. A camada de aplicação coordena os fluxos, enquanto o domínio concentra as entidades e as regras de negócio.

A persistência é acessada por interfaces de saída, implementadas pelos adaptadores JDBC. O banco H2 armazena os dados, e o Flyway gerencia a evolução do esquema.

Essa separação permite testar regras de negócio sem depender diretamente do banco de dados e reduz o acoplamento entre as camadas.
