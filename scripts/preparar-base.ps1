# Crea la base centro_copiado, carga bd-base.sql y bd.sql, y guarda la conexion en .env
param(
    [string]$Servidor = 'localhost',
    [int]$Puerto = 5432,
    [string]$Usuario = 'postgres',
    [string]$Base = 'centro_copiado'
)
$ErrorActionPreference = 'Stop'
$raiz = Split-Path $PSScriptRoot -Parent

# 1. Buscar psql: en el PATH o en la carpeta normal de PostgreSQL
$comando = Get-Command psql -ErrorAction SilentlyContinue
if ($comando) {
    $psql = $comando.Source
} else {
    $psql = Get-ChildItem "$env:ProgramFiles\PostgreSQL\*\bin\psql.exe" -ErrorAction SilentlyContinue |
        Sort-Object { [double]$_.Directory.Parent.Name } -Descending | Select-Object -First 1 -ExpandProperty FullName
}
if (-not $psql) { Write-Host 'No se encontro PostgreSQL en este equipo.' -ForegroundColor Red; exit 1 }

# 2. Pedir la clave sin mostrarla
if (-not $env:PGPASSWORD) {
    $segura = Read-Host "Clave del usuario '$Usuario' de PostgreSQL" -AsSecureString
    $env:PGPASSWORD = [Net.NetworkCredential]::new('', $segura).Password
}
$conexion = @('-h', $Servidor, '-p', $Puerto, '-U', $Usuario, '-w', '-v', 'ON_ERROR_STOP=1', '-q')

# 3. Crear la base si no existe
$existe = & $psql @conexion -d postgres -A -t -c "SELECT 1 FROM pg_database WHERE datname = '$Base'"
if ($LASTEXITCODE -ne 0) { Write-Host 'No se pudo conectar. Revisa la clave y que PostgreSQL este encendido.' -ForegroundColor Red; exit 1 }
if ($existe -eq '1') {
    $respuesta = Read-Host "La base '$Base' ya existe. Sus pedidos volveran a los datos de ejemplo. Continuar? (s/n)"
    if ($respuesta -ne 's') { Write-Host 'No se cambio nada.'; exit 0 }
} else {
    & $psql @conexion -d postgres -c "CREATE DATABASE $Base ENCODING 'UTF8' TEMPLATE template0"
    if ($LASTEXITCODE -ne 0) { exit 1 }
}

# 4. Cargar las tablas y la semilla
foreach ($archivo in 'bd-base.sql', 'bd.sql') {
    & $psql @conexion -d $Base -f (Join-Path $raiz $archivo)
    if ($LASTEXITCODE -ne 0) { Write-Host "Fallo $archivo" -ForegroundColor Red; exit 1 }
    Write-Host "$archivo cargado" -ForegroundColor Green
}

# 5. Guardar la conexion para el back (formato .properties: se escapan \ y las letras especiales)
$clave = -join ($env:PGPASSWORD.ToCharArray() | ForEach-Object {
    if ($_ -eq '\') { '\\' } elseif ([int]$_ -gt 126 -or $_ -eq ' ') { '\u{0:x4}' -f [int]$_ } else { $_ }
})
[IO.File]::WriteAllLines((Join-Path $raiz '.env'), [string[]]@(
    "DB_URL=jdbc:postgresql://${Servidor}:$Puerto/$Base",
    "DB_USER=$Usuario",
    "DB_PASSWORD=$clave"))
Write-Host 'Listo. Ahora ejecuta iniciar.cmd' -ForegroundColor Green
