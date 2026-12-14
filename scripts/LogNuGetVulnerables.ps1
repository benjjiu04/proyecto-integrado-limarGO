# obtiene la ruta real de "logs" subiendo un nivel desde la carpeta "scripts" gracias a -Resolve.
$carpetaLogs = Join-Path -Path $PSScriptRoot -ChildPath "..\logs" -Resolve
$nombreArchivo = "log_paquetes_vulnerables_dotnet.txt"
$rutaLogCompleta = Join-Path -Path $carpetaLogs -ChildPath $nombreArchivo

# obtiene la ruta real de "backend".
$carpetaBackend = Join-Path -Path $PSScriptRoot -ChildPath "..\backend" -Resolve

$fechaHoraTest = Get-Date -Format "MM-dd-yyyy HH:mm:ss"
$separador = "----------------------------------------"

# escribe el encabezado en el archivo de log.
Add-Content -Path $rutaLogCompleta -Value "`n$separador"
Add-Content -Path $rutaLogCompleta -Value "fecha y hora local del test: [$fechaHoraTest]`n"

# entra a la carpeta backend, ejecuta dotnet y guarda la salida en el archivo.
Push-Location -Path $carpetaBackend
dotnet list package --vulnerable --include-transitive | Out-File -FilePath $rutaLogCompleta -Append -Encoding utf8
$codigoSalida = $LASTEXITCODE
Pop-Location # regresa a la carpeta original

# verifica si hubo errores, para luego terminar el programa.
if ($codigoSalida -ne 0) {

    Write-Host -ForegroundColor Red -Object "El comando se ejecutó con errores:`n"
    Get-Error
    Write-Host "Programa terminado con código: $codigoSalida."
    Exit $codigoSalida
}

Add-Content -Path $rutaLogCompleta -Value "$separador`n"
Write-Host -ForegroundColor Green "Comando completado exitosamente. Log guardado en: $rutaLogCompleta"