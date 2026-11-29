# Compila y ejecuta la Plataforma Educativa en Windows, sin Docker.
#
# Uso:   .\run.ps1            (compila solo si hace falta y abre el menu)
#        .\run.ps1 -Pruebas   (ejecuta antes las pruebas JUnit)
#
# Requisito: JDK 17 o posterior. Maven NO hace falta: lo descarga mvnw.
# El script busca el JDK primero en JAVA_HOME, luego en el PATH y luego en las
# carpetas de instalacion habituales; la version elegida solo se usa en esta sesion.

param([switch]$Pruebas)

$ErrorActionPreference = 'Stop'
Set-Location -Path $PSScriptRoot

function Get-JavaVersion([string]$javaExe) {
    # java -version escribe en stderr; en PowerShell 5.1 eso se vuelve error con 'Stop'.
    $ErrorActionPreference = 'Continue'
    try {
        $salida = & $javaExe -version 2>&1 | ForEach-Object { "$_" } | Select-Object -First 1
        if ("$salida" -match 'version "(\d+)(\.(\d+))?') {
            $mayor = [int]$Matches[1]
            if ($mayor -eq 1 -and $Matches[3]) { $mayor = [int]$Matches[3] }
            return $mayor
        }
    } catch { }
    return 0
}

function Find-Jdk {
    $candidatos = @()
    if ($env:JAVA_HOME) { $candidatos += $env:JAVA_HOME }
    $enPath = Get-Command java -ErrorAction SilentlyContinue
    if ($enPath) { $candidatos += (Split-Path (Split-Path $enPath.Source -Parent) -Parent) }
    foreach ($base in @("$env:ProgramFiles\Java", "$env:ProgramFiles\OpenJDK", "$env:ProgramFiles\Eclipse Adoptium",
                        "$env:ProgramFiles\Microsoft", "$env:ProgramFiles\Amazon Corretto", "$env:ProgramFiles\Zulu")) {
        if (Test-Path $base) {
            $candidatos += Get-ChildItem $base -Directory | Sort-Object Name -Descending | ForEach-Object { $_.FullName }
        }
    }
    foreach ($dir in $candidatos) {
        $javaExe = Join-Path $dir 'bin\java.exe'
        $javacExe = Join-Path $dir 'bin\javac.exe'
        if ((Test-Path $javaExe) -and (Test-Path $javacExe)) {
            $version = Get-JavaVersion $javaExe
            if ($version -ge 17) { return @($dir, $version) }
        }
    }
    return $null
}

$encontrado = Find-Jdk
$jdk = if ($encontrado) { $encontrado[0] } else { $null }
if (-not $jdk) {
    Write-Host "No se encontro un JDK 17 o posterior." -ForegroundColor Red
    Write-Host "Instalalo con:  winget install EclipseAdoptium.Temurin.21.JDK"
    Write-Host "y vuelve a abrir la terminal antes de ejecutar .\run.ps1"
    exit 1
}
$env:JAVA_HOME = $jdk
$env:Path = "$jdk\bin;$env:Path"
Write-Host "JDK: $jdk (version $($encontrado[1]))"

# Solo se compila si hace falta: si el jar es mas reciente que todo el codigo y el pom,
# se usa tal cual. En un equipo de 2 nucleos eso ahorra entre 30 y 60 segundos de CPU.
$jar = Join-Path $PSScriptRoot 'target\plataforma-educativa.jar'
$fuentes = @(Get-Item (Join-Path $PSScriptRoot 'pom.xml')) + @(Get-ChildItem (Join-Path $PSScriptRoot 'src') -Recurse -File)
$ultimoCambio = ($fuentes | Measure-Object LastWriteTime -Maximum).Maximum
$jarAlDia = (Test-Path $jar) -and ((Get-Item $jar).LastWriteTime -gt $ultimoCambio)

if ($Pruebas -or -not $jarAlDia) {
    $objetivo = if ($Pruebas) { 'package' } else { 'package -DskipTests' }
    Write-Host "Compilando ($objetivo)..."
    & "$PSScriptRoot\mvnw.cmd" -q $objetivo.Split(' ')
    if ($LASTEXITCODE -ne 0) {
        Write-Host "La compilacion fallo. Revisa los mensajes de arriba." -ForegroundColor Red
        exit $LASTEXITCODE
    }
} else {
    Write-Host "El programa ya esta compilado y al dia: se abre sin recompilar."
}

# La consola de Windows no siempre usa UTF-8: se cambia solo mientras corre la
# aplicacion (tildes y conectores del arbol) y se restaura al salir.
$salidaAnterior = [Console]::OutputEncoding
$entradaAnterior = [Console]::InputEncoding
try {
    [Console]::OutputEncoding = New-Object System.Text.UTF8Encoding $false
    [Console]::InputEncoding = New-Object System.Text.UTF8Encoding $false
    # Memoria minima medida: la sesion completa del video usa ~42 MB reales y funciona
    # hasta con 16 MB de heap; 64 MB deja margen. SerialGC y TieredStopAtLevel=1 gastan
    # menos memoria y CPU que los valores por defecto en un equipo de 2 nucleos.
    # Codificacion: stdout.encoding existe desde Java 19; Java 17 usa sun.stdout.encoding.
    # Se pasan las dos para que las tildes salgan bien desde la version minima hacia arriba.
    # Las propiedades -D van entre comillas: PowerShell 5.1 las parte en el punto.
    & (Join-Path $jdk 'bin\java.exe') '-Xmx64m' '-XX:+UseSerialGC' '-XX:TieredStopAtLevel=1' `
        '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' '-Dstdin.encoding=UTF-8' `
        '-Dsun.stdout.encoding=UTF-8' '-Dsun.stderr.encoding=UTF-8' `
        -jar $jar @args
} finally {
    [Console]::OutputEncoding = $salidaAnterior
    [Console]::InputEncoding = $entradaAnterior
}
