Param()

$ErrorActionPreference = 'Stop'

$root = Resolve-Path (Join-Path $PSScriptRoot '..')
$libDir = Join-Path $root 'lib'
$outDir = Join-Path $root 'out'

if (!(Test-Path $outDir)) {
  Write-Host 'Output directory not found. Build first using scripts/build.ps1' -ForegroundColor Red
  exit 1
}

$jars = Get-ChildItem -Path $libDir -Filter '*.jar' | ForEach-Object { $_.FullName }
if ($jars.Count -eq 0) {
  Write-Host 'No jars found in lib/. Run scripts/setup-deps.ps1 first.' -ForegroundColor Red
  exit 1
}
$cp = [string]::Join(';', $jars)

Write-Host 'Launching application...' -ForegroundColor Cyan
java -cp "$outDir;$cp" com.example.currencyconverter.Main