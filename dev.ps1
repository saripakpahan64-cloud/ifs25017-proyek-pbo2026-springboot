<#
  Skrip bantu pengembangan KopiCraft (Windows PowerShell).
  Pemakaian:  .\dev.ps1 [run|test|verify|clean|package|env]
#>
param(
    [ValidateSet('run', 'test', 'verify', 'clean', 'package', 'env')]
    [string]$Task = 'run'
)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

function Ensure-Env {
    if (-not (Test-Path '.env')) {
        if (Test-Path '.env.example') {
            Copy-Item '.env.example' '.env'
            Write-Host '.env dibuat dari .env.example - sesuaikan DB_* dan OPENAI_* bila perlu.' -ForegroundColor Yellow
        } else {
            throw '.env dan .env.example tidak ditemukan.'
        }
    }
}

switch ($Task) {
    'env'     { Ensure-Env; Get-Content '.env' | Where-Object { $_ -notmatch '^(#|\s*$)' } }
    'run'     { Ensure-Env; & .\mvnw.cmd spring-boot:run }
    'test'    { & .\mvnw.cmd test }
    'verify'  { & .\mvnw.cmd clean verify }
    'clean'   { & .\mvnw.cmd clean }
    'package' { & .\mvnw.cmd -DskipTests -Pproduction package }
}
