Param()

$ErrorActionPreference = 'Stop'

$libDir = Join-Path $PSScriptRoot '..\lib'
if (!(Test-Path $libDir)) { New-Item -ItemType Directory -Path $libDir | Out-Null }

$deps = @(
  @{ Name='javax.json-1.1.4.jar'; Url='https://repo1.maven.org/maven2/org/glassfish/javax.json/1.1.4/javax.json-1.1.4.jar' },
  @{ Name='javax.json-api-1.1.4.jar'; Url='https://repo1.maven.org/maven2/javax/json/javax.json-api/1.1.4/javax.json-api-1.1.4.jar' }
)

foreach ($d in $deps) {
  $dest = Join-Path $libDir $d.Name
  if (!(Test-Path $dest)) {
    Write-Host "Downloading $($d.Name)" -ForegroundColor Cyan
    Invoke-WebRequest -Uri $d.Url -OutFile $dest
  } else {
    Write-Host "$($d.Name) already present" -ForegroundColor Green
  }
}

Write-Host 'Dependencies setup complete.' -ForegroundColor Green