
# Roteiro de Demonstração da API

## Sistema de Gerenciamento de Planos de Voo

Este documento apresenta um roteiro de demonstração das funcionalidades principais da API REST.

O roteiro pode ser executado pelo **Swagger UI** ou pelo **PowerShell**. Os exemplos de comandos abaixo utilizam PowerShell e pressupõem que a aplicação esteja disponível em `http://localhost:8080`.

**Swagger UI:** http://localhost:8080/swagger-ui/index.html

No Swagger, expanda o endpoint, clique em **Try it out**, preencha o corpo JSON ou os parâmetros e clique em **Execute**. Consulte o código HTTP e a resposta. Para as etapas de criação e atualização, utilize os exemplos JSON em [api.md](api.md). Guarde os IDs retornados para usá-los nas etapas seguintes. A sequência do cenário é a mesma descrita abaixo; o PowerShell automatiza a criação de datas e a reutilização dos IDs.

**Antes da apresentação:** execute o cenário em uma data futura sem reservas prévias. Como o H2 persiste os dados em arquivo, repetições podem encontrar planos de demonstrações anteriores.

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

## Roteiro curto para apresentação com Swagger

1. **GET `/api/aeroportos` e GET `/api/aerovias`:** mostrar os dados iniciais.
2. **POST `/api/planos`:** criar um plano de FLN para POA com data futura; anotar o ID.
3. **PUT `/api/planos/{id}/trechos`:** cadastrar a aerovia R8, altitude 30000, pouso e vaga 10.
4. **GET `/api/planos/{id}/validacao`:** mostrar `valido: true` e **POST `/api/planos/{id}/aprovar`**.
5. **POST `/api/planos`:** criar outro plano no mesmo horário e aerovia, com outra aeronave e vaga 11; cadastrar o mesmo trecho.
6. **GET `/api/planos/{id}/validacao`:** mostrar o conflito; tentar aprovar e observar HTTP 409.
7. **POST `/api/planos/{id}/cancelar`:** cancelar o primeiro plano; validar e aprovar o segundo.

Os valores de exemplo e as restrições estão documentados em [api.md](api.md). Para reproduzir o cenário completo com horários dinâmicos, consultas de disponibilidade e persistência, siga os comandos PowerShell abaixo.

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
$trechos = ConvertTo-Json -InputObject @(
    @{
        aerovia = "R8"
        altitude = 30000
        entrada = $data
        tipoPassagem = "POUSO"
        vaga = 10
        permanenciaMinutos = 60
    }
) -Depth 5

Invoke-RestMethod `
    -Uri "$base/planos/$id1/trechos" `
    -Method Put `
    -ContentType "application/json" `
    -Body $trechos
```

**Resultado esperado:** resposta contendo o ID do plano e `quantidadeTrechos` igual a 1.

**Observação:** o parâmetro `-InputObject` é necessário para preservar o formato de array JSON quando existe apenas um trecho. O endpoint espera uma lista de trechos, mesmo que ela contenha um único elemento.

## 6. Validar o plano

```powershell
Invoke-RestMethod "$base/planos/$id1/validacao" |
    ConvertTo-Json -Depth 10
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

Execute a aprovação somente se a validação retornar `valido: true`.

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

$plano2
```

Defina o mesmo trecho, mas utilize outra vaga no aeroporto de destino, para que o conflito seja especificamente de altitude:

```powershell
$trechos2 = ConvertTo-Json -InputObject @(
    @{
        aerovia = "R8"
        altitude = 30000
        entrada = $data
        tipoPassagem = "POUSO"
        vaga = 11
        permanenciaMinutos = 60
    }
) -Depth 5

Invoke-RestMethod `
    -Uri "$base/planos/$id2/trechos" `
    -Method Put `
    -ContentType "application/json" `
    -Body $trechos2
```

Consulte a validação:

```powershell
Invoke-RestMethod "$base/planos/$id2/validacao" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** `valido` igual a `false`, com mensagem relacionada ao conflito de disponibilidade.

Tente aprovar o segundo plano:

```powershell
try {
    Invoke-RestMethod `
        -Uri "$base/planos/$id2/aprovar" `
        -Method Post `
        -ErrorAction Stop
}
catch {
    Write-Host "Conflito detectado, como esperado."
    Write-Host "HTTP:" ([int]$_.Exception.Response.StatusCode)
    Write-Host "Mensagem:" $_.Exception.Message
}
```

**Resultado esperado:** HTTP 409 (Conflito). A aprovação é recusada, sem registrar reservas para o segundo plano.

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
Invoke-RestMethod "$base/planos/$id2/validacao" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** `valido: true`, sem erros.

Em seguida, aprove:

```powershell
Invoke-RestMethod `
    -Uri "$base/planos/$id2/aprovar" `
    -Method Post
```

**Resultado esperado:** situação `APROVADO`.

Isso demonstra que o recurso foi liberado pelo cancelamento e pôde ser utilizado por outro plano.

Confirme que a altitude voltou a ficar ocupada:

```powershell
Invoke-RestMethod `
    "$base/disponibilidade/aerovias?aerovia=R8&inicio=$inicio&fim=$fim" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** 30.000 pés aparece novamente em `altitudesOcupadas`.

## 13. Consultar as vagas no destino

O segundo plano utiliza a vaga 11 em POA.

Para consultar a ocupação após a chegada, calcule um intervalo que abranja o pouso e a permanência:

```powershell
$consultaInicio = $data
$consultaFim = ([datetime]$data).AddHours(2).ToString("yyyy-MM-ddTHH:mm:ss")

Invoke-RestMethod `
    "$base/disponibilidade/vagas?aeroporto=POA&inicio=$consultaInicio&fim=$consultaFim" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** a vaga 11 aparece em `vagasOcupadas`, pois o intervalo consultado abrange a chegada e a permanência da aeronave no aeroporto.

## 14. Consultar os planos

A consulta individual retorna dois objetos principais:

- `plano`: identificação, piloto, aeronave, origem, destino, partida e situação.
- `trechos`: aerovias, altitudes e horários do percurso.

Consulte o primeiro plano:

```powershell
$detalhe1 = Invoke-RestMethod "$base/planos/$id1"

$detalhe1.plano |
    Select-Object id, situacao, origem, destino
```

Consulte o segundo plano:

```powershell
$detalhe2 = Invoke-RestMethod "$base/planos/$id2"

$detalhe2.plano |
    Select-Object id, situacao, origem, destino

$detalhe2.trechos |
    Format-Table aerovia, altitude, entrada, chegada
```

**Resultado esperado:** o primeiro plano está `CANCELADO` e o segundo está `APROVADO`.

## 15. Verificar a persistência

Pare a aplicação com `Ctrl+C` no terminal do servidor.

Inicie novamente:

```powershell
mvn spring-boot:run
```

Após a inicialização, volte ao terminal PowerShell utilizado na demonstração.

Se estiver utilizando um terminal novo, defina novamente a URL da API:

```powershell
$base = "http://localhost:8080/api"
```

**Importante:** os identificadores `$id1` e `$id2` ficam armazenados apenas na sessão PowerShell em que foram definidos. Se abrir um terminal novo, atribua os IDs retornados durante a demonstração.

Por exemplo, na execução realizada durante o desenvolvimento:

```powershell
$id1 = 8
$id2 = 9
```

Consulte os dois planos:

```powershell
$planoCancelado = Invoke-RestMethod "$base/planos/$id1"
$planoAprovado = Invoke-RestMethod "$base/planos/$id2"

$planoCancelado.plano |
    Select-Object id, situacao, origem, destino

$planoAprovado.plano |
    Select-Object id, situacao, origem, destino
```

**Resultado esperado:** o primeiro plano permanece `CANCELADO` e o segundo permanece `APROVADO` após o reinício.

Confirme também a persistência da reserva da altitude:

```powershell
$inicio = $data
$fim = ([datetime]$data).AddHours(1).ToString("yyyy-MM-ddTHH:mm:ss")

Invoke-RestMethod `
    "$base/disponibilidade/aerovias?aerovia=R8&inicio=$inicio&fim=$fim" |
    ConvertTo-Json -Depth 10
```

**Resultado esperado:** a altitude de 30.000 pés continua ocupada.

Se estiver utilizando uma nova sessão PowerShell, redefina também `$data` com a data e hora utilizadas na criação dos planos.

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
- Os exemplos de trechos utilizam `ConvertTo-Json -InputObject @(...)` para preservar o formato de lista exigido pela API.
