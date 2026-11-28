# Construye un solo ejecutable (web React + API) en integracion\salida\rutaclara.jar
# Requisitos: JDK 21 (JAVA_HOME), Maven y Node. Uso:  .\construir.ps1 [-Maven ruta\mvn.cmd] [-SinPruebas]
param([string]$Maven = 'mvn', [switch]$SinPruebas)
$ErrorActionPreference = 'Stop'
$raiz = Split-Path $PSScriptRoot -Parent

Push-Location "$raiz\web-react"
try {
  npm ci
  if ($LASTEXITCODE) { throw 'npm ci fallo' }
  if (-not $SinPruebas) { npm test; if ($LASTEXITCODE) { throw 'Fallaron las pruebas del front-end' } }
  $env:VITE_API_URL = '/api'   # mismo origen: la web la sirve el propio servidor
  npm run build
  if ($LASTEXITCODE) { throw 'La compilacion web fallo' }
} finally { $env:VITE_API_URL = $null; Pop-Location }

$argumentos = @('-B', '-f', "$raiz\api\pom.xml", 'clean', 'package', '-Pintegrado')
if ($SinPruebas) { $argumentos += '-DskipTests' }
& $Maven @argumentos
if ($LASTEXITCODE) { throw 'Maven fallo' }

New-Item -ItemType Directory -Force "$PSScriptRoot\salida" | Out-Null
Copy-Item "$raiz\api\target\rutaclara-api.jar" "$PSScriptRoot\salida\rutaclara.jar" -Force
Write-Host "Listo: integracion\salida\rutaclara.jar  ->  java -jar rutaclara.jar  (http://localhost:8080)"
