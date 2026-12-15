# Compila y enciende el back (8080) y el front (4200), cada uno en su ventana, y abre el navegador
param([switch]$SinNavegador)
$ErrorActionPreference = 'Stop'
$raiz = Split-Path $PSScriptRoot -Parent
$front = Join-Path $raiz 'frontend'

function Stop-ConMensaje($texto) { Write-Host $texto -ForegroundColor Red; exit 1 }

function Wait-Pagina($url, $segundos) {
    for ($i = 0; $i -lt $segundos; $i++) {
        try { Invoke-WebRequest $url -UseBasicParsing -TimeoutSec 2 | Out-Null; return $true } catch { Start-Sleep 1 }
    }
    return $false
}

if (-not (Test-Path (Join-Path $raiz '.env'))) { Stop-ConMensaje 'Falta el archivo .env. Ejecuta primero preparar-base.cmd' }
foreach ($programa in 'java', 'node') {
    if (-not (Get-Command $programa -ErrorAction SilentlyContinue)) { Stop-ConMensaje "No se encontro $programa en este equipo" }
}
foreach ($puerto in 8080, 4200) {
    if (Get-NetTCPConnection -LocalPort $puerto -State Listen -ErrorAction SilentlyContinue) {
        Stop-ConMensaje "El puerto $puerto esta ocupado. Cierra el programa que lo usa y vuelve a intentar."
    }
}

Set-Location $raiz
Write-Host 'Compilando el back...'
$maven = if (Get-Command mvn -ErrorAction SilentlyContinue) { 'mvn' } else { Join-Path $raiz 'mvnw.cmd' }
& $maven -q -B -DskipTests package
if ($LASTEXITCODE -ne 0) { Stop-ConMensaje 'El back no compilo. Revisa el mensaje de arriba.' }
Start-Process cmd -WorkingDirectory $raiz -ArgumentList '/k', 'title BACK - Centro de copiado && java -jar target\centro-copiado-1.0.0.jar'

if (-not (Test-Path (Join-Path $front 'node_modules'))) {
    Write-Host 'Instalando el front (solo la primera vez)...'
    Set-Location $front
    & npm.cmd install
    if ($LASTEXITCODE -ne 0) { Stop-ConMensaje 'No se pudo instalar el front. Revisa tu conexion a internet.' }
}
Start-Process cmd -WorkingDirectory $front -ArgumentList '/k', 'title FRONT - Centro de copiado && npm start'

Write-Host 'Esperando a que enciendan...'
if (-not (Wait-Pagina 'http://localhost:8080/ws/pedidos?wsdl' 60)) { Stop-ConMensaje 'El back no respondio. Mira la ventana BACK.' }
if (-not (Wait-Pagina 'http://localhost:4200' 120)) { Stop-ConMensaje 'El front no respondio. Mira la ventana FRONT.' }
Write-Host 'Listo: http://localhost:4200' -ForegroundColor Green
if (-not $SinNavegador) { Start-Process 'http://localhost:4200' }
