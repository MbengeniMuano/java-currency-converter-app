Param()

$ErrorActionPreference = 'Stop'

$root = Resolve-Path (Join-Path $PSScriptRoot '..')
$srcDir = Join-Path $root 'src'
$libDir = Join-Path $root 'lib'
$outDir = Join-Path $root 'out'
if (!(Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir | Out-Null }

$jars = Get-ChildItem -Path $libDir -Filter '*.jar' | ForEach-Object { $_.FullName }
if ($jars.Count -eq 0) {
  Write-Host 'No jars found in lib/. Run scripts/setup-deps.ps1 first.' -ForegroundColor Red
  exit 1
}
$cp = [string]::Join(';', $jars)

$sources = Get-ChildItem -Path $srcDir -Filter '*.java' -Recurse | ForEach-Object { $_.FullName }
Write-Host "Compiling $($sources.Count) source files..." -ForegroundColor Cyan

javac -Xlint:all -cp $cp -d $outDir $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host 'Build complete.' -ForegroundColor Green