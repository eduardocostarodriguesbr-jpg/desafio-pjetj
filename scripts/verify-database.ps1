$ErrorActionPreference = "Stop"

$containerName = "desafio-pjetj-oracle"
$databaseUser = "desafio"
$databasePassword = "desafio123"
$serviceName = "FREEPDB1"

$projectRoot = Split-Path -Parent $PSScriptRoot
$verifyScript = Join-Path $projectRoot "database\99-verify.sql"

$maxTentativasHealth = 60
$intervaloHealthSegundos = 5

$maxTentativasSchema = 30
$intervaloSchemaSegundos = 5

Write-Host ""
Write-Host "========================================"
Write-Host " Validacao do banco - Desafio PJETJ"
Write-Host "========================================"
Write-Host ""

if (-not (Test-Path $verifyScript)) {

    Write-Error "Arquivo database\99-verify.sql nao encontrado."
    exit 1
}

$container = docker ps `
    --filter "name=$containerName" `
    --filter "status=running" `
    --format "{{.Names}}"

if ($container -ne $containerName) {

    Write-Error "O container '$containerName' nao esta em execucao."

    Write-Host ""
    Write-Host "Execute primeiro:"
    Write-Host "docker compose up -d"

    exit 1
}

Write-Host "Container Oracle encontrado."
Write-Host ""

Write-Host "Aguardando Oracle ficar saudavel..."

$oracleSaudavel = $false

for (
    $tentativa = 1;
    $tentativa -le $maxTentativasHealth;
    $tentativa++
) {

    $healthStatus = docker inspect `
        --format "{{if .State.Health}}{{.State.Health.Status}}{{else}}none{{end}}" `
        $containerName

    if ($healthStatus -eq "healthy") {

        $oracleSaudavel = $true
        break
    }

    if ($healthStatus -eq "unhealthy") {

        Write-Host ""
        Write-Error "O Oracle ficou unhealthy."

        Write-Host ""
        Write-Host "Ultimas linhas do log:"
        docker logs --tail 50 $containerName

        exit 1
    }

    Write-Host (
        "Oracle ainda inicializando... " +
        "tentativa $tentativa/$maxTentativasHealth"
    )

    Start-Sleep `
        -Seconds $intervaloHealthSegundos
}

if (-not $oracleSaudavel) {

    Write-Host ""
    Write-Error "Tempo limite aguardando o Oracle ficar saudavel."

    Write-Host ""
    Write-Host "Ultimas linhas do log:"
    docker logs --tail 50 $containerName

    exit 1
}

Write-Host "Oracle esta saudavel."
Write-Host ""

Write-Host "Aguardando schema DESAFIO ficar pronto..."

$schemaPronto = $false

$consultaSchema = @"
SET HEADING OFF
SET FEEDBACK OFF
SET PAGESIZE 0
SET VERIFY OFF
SET ECHO OFF

SELECT COUNT(*)
FROM user_tables
WHERE table_name = 'USUARIO';

EXIT;
"@

for (
    $tentativa = 1;
    $tentativa -le $maxTentativasSchema;
    $tentativa++
) {

    $resultado = $consultaSchema |
        docker exec -i `
            $containerName `
            sqlplus -S `
            "$databaseUser/$databasePassword@$serviceName" `
        2>$null

    if (
        $LASTEXITCODE -eq 0 -and
        ($resultado -join "`n") -match "(?m)^\s*1\s*$"
    ) {

        $schemaPronto = $true
        break
    }

    Write-Host (
        "Schema ainda inicializando... " +
        "tentativa $tentativa/$maxTentativasSchema"
    )

    Start-Sleep `
        -Seconds $intervaloSchemaSegundos
}

if (-not $schemaPronto) {

    Write-Host ""
    Write-Error "Tempo limite aguardando a inicializacao do schema DESAFIO."

    Write-Host ""
    Write-Host "Ultimas linhas do log:"
    docker logs --tail 80 $containerName

    exit 1
}

Write-Host "Schema DESAFIO pronto."
Write-Host ""
Write-Host "Executando validacoes..."
Write-Host ""

Get-Content $verifyScript |
    docker exec -i `
        $containerName `
        sqlplus -S `
        "$databaseUser/$databasePassword@$serviceName"

if ($LASTEXITCODE -ne 0) {

    Write-Error "A validacao do banco terminou com erro."
    exit $LASTEXITCODE
}

Write-Host ""
Write-Host "========================================"
Write-Host " Validacao concluida com sucesso"
Write-Host "========================================"
Write-Host ""