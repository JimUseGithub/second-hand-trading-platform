# Verify API markdown docs under docs/api against _registry.json (no Python required).
# Run from repository root:
#   powershell -ExecutionPolicy Bypass -File docs/api/scripts/verify_api_docs.ps1

$ErrorActionPreference = "Stop"
# PSScriptRoot = .../docs/api/scripts  ->  docs/api
$docsApi = Resolve-Path (Join-Path $PSScriptRoot "..") | Select-Object -ExpandProperty Path
$registryPath = Join-Path $docsApi "_registry.json"
if (-not (Test-Path $registryPath)) {
    Write-Error "Registry not found: $registryPath"
}

$json = Get-Content $registryPath -Raw -Encoding UTF8 | ConvertFrom-Json
$errors = @()

foreach ($entry in $json.entries) {
    $rel = $entry.doc
    $tokens = $entry.tokens
    $docPath = Join-Path $docsApi $rel
    if (-not (Test-Path $docPath)) {
        $errors += "Missing doc file: $rel"
        continue
    }
    $text = Get-Content $docPath -Raw -Encoding UTF8
    foreach ($t in $tokens) {
        if ($text -notlike "*$t*") {
            $errors += "${rel}: missing token '$t'"
        }
    }
}

if ($errors.Count -gt 0) {
    Write-Host "API docs verification FAILED:" -ForegroundColor Red
    $errors | ForEach-Object { Write-Host "  - $_" }
    exit 1
}

Write-Host "OK: $($json.entries.Count) registry entries verified under $docsApi"
exit 0
