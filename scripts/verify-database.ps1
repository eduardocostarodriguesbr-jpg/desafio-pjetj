$ErrorActionPreference = "Stop"

$containerName = "desafio-pjetj-oracle"
$databaseUser = "desafio"
$databasePassword = "desafio123"
$serviceName = "FREEPDB1"

$projectRoot = Split-Path -Parent $PSScriptRoot
$verifyScript = Join-Path $projectRoot "database\99-verify.sql"

Write-Host ""
Write-Host "========================================"
Write-Host " Validacao do banco - Desafio PJETJ"
Write-Host "========================================"
Write-Host ""

if (-not (Test-Path $verifyScript)) {
    Write-Error "Arquivo database\99-verify.sql nao encontrado."
    exit 1
}

$container = docker ps --filter "name=$containerName" --filter "status=running" --format "{{.Names}}"

if ($container -ne $containerName) {
    Write-Error "O container '$containerName' nao esta em execucao."
    Write-Host "Execute primeiro: docker compose up -d"
    exit 1
}

Write-Host "Container Oracle encontrado."
Write-Host "Executando validacoes..."
Write-Host ""

Get-Content $verifyScript |
    docker exec -i $containerName sqlplus -S "$databaseUser/$databasePassword@$serviceName"

if ($LASTEXITCODE -ne 0) {
    Write-Error "A validacao do banco terminou com erro."
    exit $LASTEXITCODE
}

Write-Host ""
Write-Host "========================================"
Write-Host " Validacao concluida"
Write-Host "========================================"
Write-Host ""