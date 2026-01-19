# Script para compilar el proyecto desde Windows PowerShell
# Uso: Ejecutar desde PowerShell: .\compile.ps1

$src = "C:\Proyecto final borrador\Proyecto borrador 2\Proyecto borrador 3\Proyecto borrador 3\src"
$out = "C:\Proyecto final borrador\Proyecto borrador 2\Proyecto borrador 3\Proyecto borrador 3\out\production\Proyecto borrador 3"

if (!(Test-Path $out)) {
    New-Item -ItemType Directory -Path $out -Force | Out-Null
}

Push-Location $src
Write-Output "Compilando archivos .java desde: $src"
javac -d "$out" -Xlint:all *.java
if ($LASTEXITCODE -eq 0) {
    Write-Output "Compilación completada correctamente. Archivos .class en: $out"
} else {
    Write-Output "La compilación falló. Revise los mensajes de error arriba."
}
Pop-Location

