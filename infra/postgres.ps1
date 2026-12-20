param(
    [ValidateSet('start', 'stop', 'status')]
    [string]$Action = 'status'
)

$ErrorActionPreference = 'Stop'

$bin = Join-Path $env:LOCALAPPDATA 'Programs\pgsql\bin'
$data = Join-Path $env:LOCALAPPDATA 'eyehelp\pgdata'
$log = Join-Path $env:LOCALAPPDATA 'eyehelp\postgres.log'
$port = 5432

function Test-PgReady {
    & (Join-Path $bin 'pg_isready.exe') -h 127.0.0.1 -p $port *> $null
    return $LASTEXITCODE -eq 0
}

if (-not (Test-Path (Join-Path $bin 'pg_ctl.exe'))) {
    throw "PostgreSQL is not installed: $bin"
}

switch ($Action) {
    'start' {
        if (Test-PgReady) {
            "PostgreSQL is already running: 127.0.0.1:$port"
            break
        }
        $commandLine = "`"$(Join-Path $bin 'pg_ctl.exe')`" -D `"$data`" -l `"$log`" -o `"-p $port`" start"
        $result = Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{ CommandLine = $commandLine }
        if ($result.ReturnValue -ne 0) {
            throw "Failed to start PostgreSQL, ReturnValue=$($result.ReturnValue)"
        }
        for ($i = 0; $i -lt 20; $i++) {
            Start-Sleep -Milliseconds 500
            if (Test-PgReady) {
                "PostgreSQL started: 127.0.0.1:$port"
                break
            }
        }
        if (-not (Test-PgReady)) {
            throw "PostgreSQL start timed out. Check log: $log"
        }
    }
    'stop' {
        if (-not (Test-PgReady)) {
            "PostgreSQL is not running"
            break
        }
        & (Join-Path $bin 'pg_ctl.exe') -D $data stop -m fast
    }
    'status' {
        if (Test-PgReady) {
            "PostgreSQL is running: 127.0.0.1:$port"
        } else {
            "PostgreSQL is not running"
        }
    }
}
