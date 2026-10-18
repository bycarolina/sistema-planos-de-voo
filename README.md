# Sistema de Gestão de Planos de Voo

Backend Java/Spring Boot com arquitetura hexagonal, conforme projeto da equipe.

## Estado atual

**Etapa 1: estrutura inicial do repositório.** Ainda não existem endpoints, entidades, regras de negócio ou dados de demonstração. Não é uma entrega final.

## Requisitos

- JDK 25
- Maven compatível (ou Maven Wrapper a adicionar)

## Executar

```bash
mvn spring-boot:run
```

A base H2 em arquivo será criada em `data/` e não deve ser versionada. O Flyway está habilitado e o primeiro arquivo de migração é apenas um marcador inicial.

## Organização

- `domain`: modelo e regras de negócio, sem dependência de Spring/JPA.
- `application`: portas, comandos e serviços de casos de uso.
- `adapters/in/rest`: API HTTP e DTOs.
- `adapters/out/persistence`: JPA e adaptadores de persistência.
- `config`: integração de componentes.
- `docs/uml` e `docs/c4`: diagramas a incorporar da documentação da equipe.

## Próximos passos

Implementar entidades de domínio; casos de uso; esquema SQL e dados iniciais; persistência; API REST; testes; OpenAPI e data de referência para demonstração.
