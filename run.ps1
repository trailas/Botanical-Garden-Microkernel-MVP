param(
    [switch]$SkipBuild,
    [switch]$SkipRun
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not $SkipBuild) {
    Write-Host "Building Tema 3 modules..."
    mvn package
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
}

Write-Host "Syncing plugin jars..."
powershell -ExecutionPolicy Bypass -File "$PSScriptRoot\sync-plugins.ps1"
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

if (-not $SkipRun) {
    Write-Host "Starting Tema 3 application..."
    mvn -f "$PSScriptRoot\kernel-app\pom.xml" javafx:run
    exit $LASTEXITCODE
}
