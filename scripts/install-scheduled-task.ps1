param(
  [string]$ProjectDir = (Resolve-Path "$PSScriptRoot\.."),
  [string]$Time = "13:30",
  [string]$OutDir = "$env:USERPROFILE\bcb\downloads"
)

$ErrorActionPreference = "Stop"

$jar = Join-Path $ProjectDir "target\cotacoes-bacem-1.0.0.jar"
if (!(Test-Path $jar)) {
  Write-Host "Jar não encontrado em: $jar"
  Write-Host "Compile antes: mvn -f `"$ProjectDir\pom.xml`" -DskipTests package"
  exit 1
}

$java = "java"  # usa o java do PATH
$taskName = "BCB_Cotacoes_Fechamento_Diario"

# Monta argumentos pro java. Atenção: se tiver espaços no caminho, o Task Scheduler lida bem com Arguments.
$arguments = "-jar `"$jar`" --out=`"$OutDir`""

$action = New-ScheduledTaskAction -Execute $java -Argument $arguments -WorkingDirectory $ProjectDir
$trigger = New-ScheduledTaskTrigger -Daily -At ([datetime]::ParseExact($Time, "HH:mm", $null))

# Roda com o usuário atual; você pode trocar para uma conta de serviço se quiser.
Register-ScheduledTask -TaskName $taskName -Action $action -Trigger $trigger -Force | Out-Null

Write-Host "Tarefa criada/atualizada: $taskName"
Write-Host "Horário: $Time"
Write-Host "Saída: $OutDir"
Write-Host "Para testar agora: Start-ScheduledTask -TaskName $taskName"
