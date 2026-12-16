
param(

    [Parameter(Mandatory = $false)]
    [ValidatePattern('^[a-z][a-z0-9-]*$')]
    [string]$Cenario = "smoke"
)

$ErrorActionPreference = "Stop"

# Configuracao do projeto

$raizProjeto = (
    Resolve-Path (Join-Path $PSScriptRoot "../..")
).Path

$baseUrl = "http://127.0.0.1:8080"

$arquivoCenario = Join-Path `
    $PSScriptRoot "scenarios/$Cenario.js"

$diretorioRelatorio = Join-Path `
    $raizProjeto "build/reports/k6/$Cenario"

$arquivoHtml = Join-Path `
    $diretorioRelatorio "relatorio.html"

$arquivoJson = Join-Path `
    $diretorioRelatorio "resumo.json"

$arquivoTxt = Join-Path `
    $diretorioRelatorio "execucao.txt"

# Preservar configuracoes originais

$encodingConsoleAnterior = [Console]::OutputEncoding

$encodingPowerShellAnterior = $OutputEncoding

$utf8 = [System.Text.UTF8Encoding]::new($false)

$variaveisDashboard = @{
    K6_WEB_DASHBOARD        = "true"
    K6_WEB_DASHBOARD_EXPORT = $arquivoHtml
    K6_WEB_DASHBOARD_PORT   = "-1"
    K6_WEB_DASHBOARD_PERIOD = "1s"
    K6_WEB_DASHBOARD_OPEN   = "false"
}

$variaveisAnteriores = @{}

foreach ($nome in $variaveisDashboard.Keys) {

    $variaveisAnteriores[$nome] = `
        [Environment]::GetEnvironmentVariable(
            $nome,
            "Process"
        )
}

$codigoK6 = $null

$codigoSaida = 1

try {

    # Validar ferramentas e cenario

    $k6 = Get-Command k6 `
        -CommandType Application `
        -ErrorAction Stop

    if (-not (Test-Path -LiteralPath $arquivoCenario -PathType Leaf)) {

        throw "Cenario nao encontrado: $arquivoCenario"
    }

    # Validar disponibilidade da aplicacao

    $health = Invoke-RestMethod `
        -Uri "$baseUrl/health" `
        -TimeoutSec 10

    if ($health.status -ne "UP") {

        throw "Aplicacao indisponivel."
    }

    # Criar diretorio de evidencias

    New-Item `
        -Path $diretorioRelatorio `
        -ItemType Directory `
        -Force | Out-Null

    # Remover evidencias anteriores do cenario

    foreach ($arquivo in @(
        $arquivoHtml,
        $arquivoJson,
        $arquivoTxt
    )) {

        if (Test-Path -LiteralPath $arquivo) {

            Remove-Item -LiteralPath $arquivo -Force
        }
    }

    # Configurar UTF-8

    [Console]::OutputEncoding = $utf8

    $OutputEncoding = $utf8

    # Configurar dashboard

    foreach ($nome in $variaveisDashboard.Keys) {

        [Environment]::SetEnvironmentVariable(
            $nome,
            $variaveisDashboard[$nome],
            "Process"
        )
    }

    # Exibir dados da execucao

    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host " EXECUCAO DE PERFORMANCE - K6" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "Cenario: $Cenario"
    Write-Host "Base URL: $baseUrl"
    Write-Host "Relatorios: $diretorioRelatorio"
    Write-Host ""

    # Configurar argumentos do k6

    $argumentos = @(

        "run"

        "--no-color"

        "--log-output"
        "stdout"

        "--new-machine-readable-summary"

        "--summary-export"
        $arquivoJson

        "-e"
        "BASE_URL=$baseUrl"
    )

    if ($Cenario -eq "smoke") {

        $argumentos += @(
            "-e"
            "GERAR_RELATORIO_HTML=true"
        )
    }

    $argumentos += $arquivoCenario

    # Executar k6 e registrar evidencias

    $preferenciaAnterior = $ErrorActionPreference

    try {

        $ErrorActionPreference = "Continue"

        & $k6.Source @argumentos 2>&1 |
            ForEach-Object {
                $_.ToString()
            } |
            Tee-Object `
                -FilePath $arquivoTxt `
                -ErrorAction Stop

        $codigoK6 = $LASTEXITCODE

        $codigoSaida = $codigoK6

    } finally {

        $ErrorActionPreference = $preferenciaAnterior
    }

    # Validar arquivos gerados

    $arquivosAusentes = @()

    foreach ($arquivo in @(
        $arquivoHtml,
        $arquivoJson,
        $arquivoTxt
    )) {

        $item = Get-Item `
            -LiteralPath $arquivo `
            -ErrorAction SilentlyContinue

        if (
            $null -eq $item -or
            $item.Length -eq 0
        ) {

            $arquivosAusentes += $arquivo
        }
    }

    if ($arquivosAusentes.Count -gt 0) {

        foreach ($arquivo in $arquivosAusentes) {

            Write-Warning "Evidencia ausente ou vazia: $arquivo"
        }

        if ($codigoSaida -eq 0) {

            $codigoSaida = 1
        }
    }

    # Padronizar TXT em UTF-8
    # Registrar codigo de saida

    if (Test-Path -LiteralPath $arquivoTxt) {

        $conteudo = Get-Content `
            -LiteralPath $arquivoTxt -Raw

        $conteudo += "`r`n"
        $conteudo += "========================================`r`n"
        $conteudo += "Cenario: $Cenario`r`n"
        $conteudo += "Exit Code k6: $codigoK6`r`n"
        $conteudo += "Exit Code: $codigoSaida`r`n"
        $conteudo += "========================================`r`n"

        [System.IO.File]::WriteAllText(
            $arquivoTxt,
            $conteudo,
            $utf8
        )
    }

    # Exibir arquivos de evidencias

    Write-Host ""
    Write-Host "EVIDENCIAS GERADAS" -ForegroundColor Cyan
    Write-Host ""

    Get-ChildItem `
        -LiteralPath $diretorioRelatorio `
        -File |
        Select-Object Name, Length, LastWriteTime |
        Format-Table -AutoSize

} catch {

    Write-Host ""
    Write-Host "ERRO: $($_.Exception.Message)" `
        -ForegroundColor Red

    if ($null -ne $codigoK6 -and $codigoK6 -ne 0) {

        $codigoSaida = $codigoK6

    } else {

        $codigoSaida = 1
    }

} finally {

    # Restaurar variaveis de ambiente

    foreach ($nome in $variaveisDashboard.Keys) {

        [Environment]::SetEnvironmentVariable(
            $nome,
            $variaveisAnteriores[$nome],
            "Process"
        )
    }

    # Restaurar encoding original

    [Console]::OutputEncoding = $encodingConsoleAnterior

    $OutputEncoding = $encodingPowerShellAnterior
}

# Resultado final

Write-Host ""
Write-Host "========================================"

if ($codigoSaida -eq 0) {

    Write-Host "RESULTADO: PASSED" -ForegroundColor Green

} else {

    Write-Host "RESULTADO: FAILED" -ForegroundColor Red
}

Write-Host "Exit Code: $codigoSaida"
Write-Host "========================================"

exit $codigoSaida
