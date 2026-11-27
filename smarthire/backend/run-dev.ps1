# Load private local credentials
$localSettings = Join-Path $PSScriptRoot "run-dev.local.ps1"

if (-not (Test-Path $localSettings)) {
    Write-Error "Missing local credentials file"
    exit 1
}

. $localSettings

$env:JAVA_TOOL_OPTIONS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"

mvn spring-boot:run