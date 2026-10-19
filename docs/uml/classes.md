
# Diagrama UML — Classes do Domínio

O diagrama apresenta as principais entidades do Sistema de Gestão de Planos de Voo e seus relacionamentos.

```mermaid
classDiagram
    direction TB

    class PlanoDeVoo {
        -Long identificador
        -Piloto piloto
        -Aeronave aeronave
        -Aeroporto origem
        -Aeroporto destino
        -LocalDateTime dataHoraPartida
        -SituacaoPlano situacao
        +adicionarTrecho()
        +substituirPercurso()
        +editar()
        +aprovar()
        +cancelar()
        +abandonar()
    }

    class Piloto {
        -Long identificador
        -String nome
    }

    class Aeronave {
        <<abstract>>
        -String prefixo
        -double velocidadeCruzeiro
        -double autonomia
    }

    class AeronaveParticular
    class AeronavePassageiros
    class AeronaveCarga

    class Aeroporto {
        -String codigo
        -String nome
        -int quantidadeVagas
    }

    class Aerovia {
        -String identificador
        -Aeroporto origem
        -Aeroporto destino
        -double distancia
    }

    class Trecho {
        -Aerovia aerovia
        -int altitude
        -LocalDateTime horarioEntrada
        -TipoPassagem tipoPassagem
    }

    class ReservaAerovia {
        -Aerovia aerovia
        -int altitude
        -LocalDateTime inicioSlot
    }

    class ReservaVaga {
        -Aeroporto aeroporto
        -int numeroVaga
        -LocalDateTime inicioSlot
    }

    class SituacaoPlano {
        <<enumeration>>
        EM_EDICAO
        APROVADO
        CANCELADO
        ABANDONADO
    }

    class TipoPassagem {
        <<enumeration>>
        POUSO
        SOBREVOO
    }

    Aeronave <|-- AeronaveParticular
    Aeronave <|-- AeronavePassageiros
    Aeronave <|-- AeronaveCarga

    PlanoDeVoo --> Piloto
    PlanoDeVoo --> Aeronave
    PlanoDeVoo --> Aeroporto : origem e destino
    PlanoDeVoo *-- "0..*" Trecho
    PlanoDeVoo --> SituacaoPlano

    Trecho --> Aerovia
    Trecho --> TipoPassagem

    Aerovia --> Aeroporto : origem e destino

    ReservaAerovia --> Aerovia
    ReservaVaga --> Aeroporto
```

## Descrição

O `PlanoDeVoo` é a entidade central do domínio. Ele associa um piloto, uma aeronave, os aeroportos de origem e destino e um conjunto ordenado de trechos.

Cada `Trecho` utiliza uma `Aerovia` e informa altitude, horário de entrada e tipo de passagem.

A classe abstrata `Aeronave` possui especializações para aeronaves particulares, de passageiros e de carga.

As reservas de aerovia e de vaga representam a ocupação de recursos em intervalos de tempo.

A situação do plano controla as operações permitidas durante seu ciclo de vida.
