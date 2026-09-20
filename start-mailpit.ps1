$ErrorActionPreference = "Stop"
$mailpitExe = Join-Path $PSScriptRoot "tools\mailpit\mailpit.exe"
$mailpitDb = Join-Path $PSScriptRoot "tools\mailpit\mailpit.db"

if (-not (Test-Path -LiteralPath $mailpitExe)) {
    throw "Mailpit executable is missing. Run 'docker compose up -d mailpit' instead."
}

try {
    $ready = Invoke-WebRequest -UseBasicParsing "http://127.0.0.1:8025/readyz" -TimeoutSec 1
    if ($ready.StatusCode -eq 200) {
        Write-Host "Mailpit is already running at http://127.0.0.1:8025"
        exit 0
    }
} catch {}

Start-Process -FilePath $mailpitExe -ArgumentList @(
    "--listen", "127.0.0.1:8025",
    "--smtp", "127.0.0.1:1025",
    "--database", $mailpitDb,
    "--disable-version-check"
) -WindowStyle Hidden

for ($attempt = 0; $attempt -lt 20; $attempt++) {
    try {
        $ready = Invoke-WebRequest -UseBasicParsing "http://127.0.0.1:8025/readyz" -TimeoutSec 1
        if ($ready.StatusCode -eq 200) {
            Write-Host "Mailpit started: http://127.0.0.1:8025"
            exit 0
        }
    } catch {}
    Start-Sleep -Milliseconds 250
}

throw "Mailpit did not become ready."
