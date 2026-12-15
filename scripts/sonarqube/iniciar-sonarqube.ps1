
$ErrorActionPreference = "Stop"

$container = "sonarqube"
$url = "http://localhost:9000"
$timeout = 300

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " INICIALIZACAO DO SONARQUBE" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# 1. Validar Docker Engine.
Write-Host "[1/4] Validando Docker Engine..."

docker info --format '{{.ServerVersion}}'

if ($LASTEXITCODE -ne 0) {
    throw "Docker indisponivel. Abra o Docker Desktop."
}

Write-Host "Docker Engine disponivel." -ForegroundColor Green

# 2. Configurar requisito do Elasticsearch.
Write-Host "[2/4] Configurando vm.max_map_count..."

wsl -d docker-desktop -u root sysctl -w vm.max_map_count=524288

if ($LASTEXITCODE -ne 0) {
    throw "Falha ao configurar vm.max_map_count."
}

Write-Host "Parametro configurado." -ForegroundColor Green

# 3. Validar e iniciar o container.
Write-Host "[3/4] Verificando container SonarQube..."

$running = docker inspect --format '{{.State.Running}}' $container

if ($LASTEXITCODE -ne 0) {
    throw "Container SonarQube nao encontrado."
}

if ($running -ne "true") {

    docker start $container

    if ($LASTEXITCODE -ne 0) {
        throw "Falha ao iniciar o container."
    }

    Write-Host "Container iniciado." -ForegroundColor Green

} else {

    Write-Host "Container ja esta em execucao." -ForegroundColor Green
}

# 4. Aguardar disponibilidade do servidor.
Write-Host "[4/4] Validando disponibilidade do SonarQube..."

$inicio = Get-Date
$status = ""

while (((Get-Date) - $inicio).TotalSeconds -lt $timeout) {

    try {

        $resposta = Invoke-RestMethod `
            -Uri "$url/api/system/status" `
            -TimeoutSec 5

        $status = $resposta.status

        if ($status -eq "UP") {

            Write-Host ""
            Write-Host "========================================" -ForegroundColor Green
            Write-Host " SONARQUBE OPERACIONAL" -ForegroundColor Green
            Write-Host "========================================" -ForegroundColor Green

            Write-Host "Status: $status"
            Write-Host "Versao: $($resposta.version)"
            Write-Host "Endereco: $url"

            exit 0
        }

        Write-Host "Status atual: $status"

    } catch {

        Write-Host "Aguardando inicializacao do servidor..."
    }

    Start-Sleep -Seconds 5
}

Write-Host "Tempo limite de inicializacao excedido." -ForegroundColor Red

docker logs --tail 30 $container

exit 1
