
# Roteiro de Demonstração da API

## Sistema de Gerenciamento de Planos de Voo

Este documento apresenta um roteiro de demonstração das funcionalidades principais da API REST.

Os exemplos utilizam PowerShell e pressupõem que a aplicação esteja disponível em `http://localhost:8080`.

O roteiro demonstra:

1. Consulta dos dados cadastrados.
2. Consulta dos planos iniciais aprovados.
3. Criação de um plano de voo.
4. Definição e validação do percurso.
5. Aprovação e reserva de recursos.
6. Detecção de conflito de altitude.
7. Cancelamento e liberação das reservas.
8. Aprovação de um plano após a liberação dos recursos.
9. Consulta de disponibilidade de vagas.
10. Verificação da persistência.

## 1. Iniciar a aplicação

Na raiz do projeto:

```powershell
mvn spring-boot:run
```

Mantenha o servidor em execução.

Em outro terminal PowerShell:

```powershell
$base = "http://localhost:8080/api"
```

## 2. Consultar os cadastros

```powershell
Invoke-RestMethod "$base/pilotos"
Invoke-RestMethod "$base/aeroportos"
Invoke-RestMethod "$base/aerovias"
Invoke-RestMethod "$base/aeronaves"
```

**Resultado esperado:** respostas JSON contendo os registros cadastrados.

O banco é inicializado com aeroportos, aerovias, pilotos e aeronaves por meio das migrações Flyway.

## 3. Consultar os planos aprovados

```powershell
Invoke-RestMethod "$base/planos?situacao=APROVADO" |
    Select-Object -ExpandProperty id
```

Também é possível exibir o resumo completo:

```powershell
Invoke-RestMethod "$base/planos?situacao=APROVADO" |
    Format-Table id, origem, destino, partida, situacao
```

**Resultado esperado:** os cinco planos iniciais aprovados, além de eventuais planos aprovados em demonstrações anteriores.

### Planos iniciais

| ID | Origem | Destino | Partida | Aerovia |
|---|---|---|---|---|
| 1 | POA | FLN | 20/11/2026 08h | R1 |
| 2 | POA | GRU | 20/11/2026 09h | R2 |
| 3 | FLN | CWB | 20/11/2026 10h | R4 |
| 4 | CWB | GRU | 20/11/2026 11h | R6 |
| 5 | GRU | CWB | 20/11/2026 13h | R7 |

Esses planos utilizam cinco das oito aerovias originais.

## 4. Criar um plano de demonstração

Para evitar conflitos com os planos iniciais, a demonstração utiliza uma data futura.

Defina uma partida para o dia seguinte à execução, às 15h:

```powershell
$data = (Get-Date).Date.AddDays(1).AddHours(15).ToString("yyyy-MM-ddTHH:mm:ss")
```

Crie um plano de FLN para POA, utilizando a aeronave de passageiros `PT-GHI`:

```powershell
$corpo = @{
    pilotoId = 1
    aeronavePrefixo = "PT-GHI"
    origem = "FLN"
    destino = "POA"
    partida = $data
} | ConvertTo-Json

$plano1 = Invoke-RestMethod `
    -Uri "$base/planos" `
    -Method Post `
    -ContentType "application/json" `
    -Body $corpo

$plano1
```

**Resultado esperado:** HTTP 201 e situação `EM_EDICAO`.

Guarde o identificador retornado:

```powershell
$id1 = $plano1.id
```

## 5. Definir o percurso

A aerovia R8 liga FLN a POA, com distância de 363 km.

Defina um trecho a 30.000 pés, com pouso no destino e permanência de 60 minutos na vaga 10:

```powershell
$trechos = @(
    @{
        aerovia = "R8"
        altitude = 30000
        entrada = $data
        tipoPassagem = "POUSO"
        vaga = 10
        permanenciaMinutos = 60
    }
) | ConvertTo-Json -Depth 5

Invoke-RestMethod `
    -Uri "$base/planos/$id1/trechos" `
    -Method Put `
    -ContentType "application/json" `
    -Body $trechos
```

**Resultado esperado:** resposta contendo o ID do plano e `quantidadeTrechos` igual a 1.

## 6. Validar o plano

```powershell
Invoke-RestMethod "$base/planos/$id1/validacao"
```

**Resultado esperado:**

```json
{
  "valido": true,
  "erros": []
}
```

A validação verifica o percurso, as restrições operacionais e a disponibilidade de recursos.

## 7. Aprovar o plano

```powershell
Invoke-RestMethod `
    -Uri "$base/planos/$id1/aprovar" `
    -Method Post
```

**Resultado esperado:** situação `APROVADO`.

A aprovação registra as reservas correspondentes ao trecho e ao pouso.

## 8. Consultar a ocupação da altitude

Defina um intervalo de consulta:

```powershell
$inicio = $data
$fim = ([datetime]$data).AddHours(1).ToString("yyyy-MM-ddTHH:mm:ss")
```

Consulte a disponibilidade da aerovia R8:

```powershell
Invoke-RestMethod `
    "$base/disponibilidade/aerovias?aerovia=R8&inicio=$inicio&fim=$fim" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** a altitude de 30.000 pés aparece em `altitudesOcupadas`.

## 9. Criar um segundo plano para demonstrar conflito

Crie outro plano na mesma aerovia, no mesmo horário e altitude, utilizando uma aeronave de passageiros diferente.

```powershell
$corpo2 = @{
    pilotoId = 2
    aeronavePrefixo = "PT-JKL"
    origem = "FLN"
    destino = "POA"
    partida = $data
} | ConvertTo-Json

$plano2 = Invoke-RestMethod `
    -Uri "$base/planos" `
    -Method Post `
    -ContentType "application/json" `
    -Body $corpo2

$id2 = $plano2.id
```

Defina o mesmo trecho, mas utilize outra vaga no aeroporto de destino, para que o conflito seja especificamente de altitude:

```powershell
$trechos2 = @(
    @{
        aerovia = "R8"
        altitude = 30000
        entrada = $data
        tipoPassagem = "POUSO"
        vaga = 11
        permanenciaMinutos = 60
    }
) | ConvertTo-Json -Depth 5

Invoke-RestMethod `
    -Uri "$base/planos/$id2/trechos" `
    -Method Put `
    -ContentType "application/json" `
    -Body $trechos2
```

Consulte a validação:

```powershell
Invoke-RestMethod "$base/planos/$id2/validacao"
```

**Resultado esperado:** `valido` igual a `false`, com mensagem relacionada ao conflito de disponibilidade.

Tente aprovar o segundo plano:

```powershell
try {
    Invoke-RestMethod `
        -Uri "$base/planos/$id2/aprovar" `
        -Method Post `
        -ErrorAction Stop
} catch {
    Write-Host "Conflito detectado, como esperado."
    Write-Host $_.Exception.Message
}
```

**Resultado esperado:** a aprovação é recusada por conflito de recursos, sem registrar reservas para o segundo plano.

## 10. Cancelar o primeiro plano

O cancelamento só é permitido antes da partida.

```powershell
Invoke-RestMethod `
    -Uri "$base/planos/$id1/cancelar" `
    -Method Post
```

**Resultado esperado:** situação `CANCELADO`.

O cancelamento libera as reservas do primeiro plano.

## 11. Verificar a liberação da altitude

Consulte novamente a disponibilidade:

```powershell
Invoke-RestMethod `
    "$base/disponibilidade/aerovias?aerovia=R8&inicio=$inicio&fim=$fim" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** a altitude de 30.000 pés deixa de aparecer como ocupada, desde que não exista outra reserva independente para o mesmo recurso e intervalo.

## 12. Aprovar o segundo plano

Com a reserva anterior liberada, valide novamente:

```powershell
Invoke-RestMethod "$base/planos/$id2/validacao"
```

Em seguida, aprove:

```powershell
Invoke-RestMethod `
    -Uri "$base/planos/$id2/aprovar" `
    -Method Post
```

**Resultado esperado:** situação `APROVADO`.

Isso demonstra que o recurso foi liberado pelo cancelamento e pôde ser utilizado por outro plano.

## 13. Consultar as vagas no destino

O segundo plano utiliza a vaga 11 em POA.

Para consultar a ocupação após a chegada, calcule um intervalo que abranja o pouso:

```powershell
$consultaInicio = ([datetime]$data).AddHours(1).ToString("yyyy-MM-ddTHH:mm:ss")
$consultaFim = ([datetime]$data).AddHours(3).ToString("yyyy-MM-ddTHH:mm:ss")

Invoke-RestMethod `
    "$base/disponibilidade/vagas?aeroporto=POA&inicio=$consultaInicio&fim=$consultaFim" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** a vaga 11 aparece em `vagasOcupadas` nos intervalos efetivamente reservados para o pouso.

## 14. Consultar o plano aprovado

```powershell
Invoke-RestMethod "$base/planos/$id2" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** detalhes do plano e de seu trecho, com situação `APROVADO`.

## 15. Verificar a persistência

Pare a aplicação com `Ctrl+C`.

Inicie novamente:

```powershell
mvn spring-boot:run
```

Em outro terminal, consulte o plano criado:

```powershell
$base = "http://localhost:8080/api"

Invoke-RestMethod "$base/planos/$id2" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** o plano continua cadastrado e aprovado após reiniciar a aplicação.

Também é possível consultar novamente a disponibilidade da aerovia e das vagas, confirmando que as reservas permanecem registradas.

## 16. Executar os testes automatizados

Com o servidor parado:

```powershell
mvn clean test
```

**Resultado verificado durante o desenvolvimento:**

```text
Tests run: 51, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Observações

- Os identificadores dos novos planos são gerados pelo banco e podem variar.
- Os exemplos pressupõem que os pilotos, aeronaves, aeroportos e aerovias iniciais estejam cadastrados.
- O roteiro cria novos planos e altera o estado do banco persistente.
- Os dados iniciais não são excluídos durante a demonstração.
- Caso a data escolhida já contenha reservas, selecione outro dia futuro.
- As regras de disponibilidade são avaliadas por slots horários, considerando qualquer fração de hora utilizada.
