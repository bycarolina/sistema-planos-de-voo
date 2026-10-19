
# C4 — Nível 1: Diagrama de Contexto

## Sistema de Gerenciamento de Planos de Voo

Este diagrama apresenta o sistema como uma unidade e identifica seus usuários e as interações com o ambiente externo.

```mermaid
flowchart LR
    Usuario["Usuário da API<br/>(operador de planos de voo)"]
    Sistema["Sistema de Gerenciamento<br/>de Planos de Voo<br/>(API REST)"]

    Usuario -->|"Cadastra pilotos, aeronaves,<br/>aeroportos e aerovias"| Sistema
    Usuario -->|"Cria, edita, valida, aprova,<br/>cancela e consulta planos"| Sistema
    Usuario -->|"Consulta disponibilidade<br/>de altitudes e vagas"| Sistema
    Sistema -->|"Retorna resultados,<br/>situações e conflitos"| Usuario

    classDef pessoa fill:#e9d5ff,stroke:#7e22ce,color:#3b0764
    classDef sistema fill:#dbeafe,stroke:#2563eb,color:#1e3a8a

    class Usuario pessoa
    class Sistema sistema
```

## Descrição

O Sistema de Gerenciamento de Planos de Voo disponibiliza uma API REST para o gerenciamento de operações de voo em uma rede de aeroportos e aerovias direcionais.

O usuário da API pode cadastrar entidades, criar e modificar planos em edição, validar restrições operacionais, aprovar planos e consultar a ocupação de recursos.

Na aprovação, o sistema verifica a disponibilidade das altitudes nas aerovias e das vagas de estacionamento nos aeroportos, registrando as reservas correspondentes.

A persistência dos dados é um detalhe interno da solução e será apresentada no diagrama C4 de nível 2.

## Limites do sistema

- **Dentro do sistema:** regras de domínio, gerenciamento de planos, validações, reservas, consultas e persistência.
- **Fora do sistema:** operadores e clientes HTTP que consomem a API REST.
- **Integrações externas:** não há dependência de serviços externos para executar as operações principais.
