
# Diagrama C4 — Contêineres

```mermaid
flowchart LR
    Usuario["Usuário / Cliente HTTP"]

    subgraph Sistema["Sistema de Gestão de Planos de Voo"]
        API["API REST — Spring Boot"]
        Aplicacao["Casos de Uso"]
        Dominio["Domínio — Regras de Negócio"]
        Persistencia["Adaptadores JDBC"]
        Banco[("Banco H2")]
    end

    Usuario -->|"HTTP / JSON"| API
    API --> Aplicacao
    Aplicacao --> Dominio
    Aplicacao -->|"Portas de saída"| Persistencia
    Persistencia -->|"SQL / JDBC"| Banco
```

## Descrição

O usuário interage com a API REST por meio de requisições HTTP.

Os controladores encaminham as operações aos serviços de aplicação, responsáveis por coordenar os casos de uso.

As regras de negócio são implementadas no domínio, sem dependência direta de tecnologias externas.

O acesso ao banco de dados ocorre por meio de portas de saída e adaptadores JDBC.

O banco H2 armazena pilotos, aeronaves, aeroportos, aerovias, planos, trechos e reservas.
