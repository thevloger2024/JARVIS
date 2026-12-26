param(
    [Parameter(Mandatory = $true)]
    [string]$Source,
    [string]$Output = (Join-Path (Split-Path $PSScriptRoot -Parent) "private_voice\ASSET-007-reference.wav")
)

$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

$SourcePath = (Resolve-Path -LiteralPath $Source).Path
if (-not (Test-Path -LiteralPath $SourcePath -PathType Leaf)) {
    throw "Source audio file not found: $SourcePath"
}

$Ffmpeg = Get-Command "ffmpeg" -ErrorAction SilentlyContinue
if (-not $Ffmpeg) {
    throw "ffmpeg was not found. Install a trusted local ffmpeg build, reopen PowerShell, and rerun this script. No audio was uploaded."
}

$OutputPath = [System.IO.Path]::GetFullPath($Output)
if (Test-Path -LiteralPath $OutputPath) {
    throw "Output already exists. Choose a new output path or move the existing file first: $OutputPath"
}
$OutputDirectory = Split-Path -Parent $OutputPath
New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null

& $Ffmpeg.Source -nostdin -hide_banner -loglevel error -i $SourcePath -vn -ac 1 -ar 24000 -c:a pcm_s16le -f wav $OutputPath
if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath $OutputPath)) {
    Remove-Item -LiteralPath $OutputPath -Force -ErrorAction SilentlyContinue
    throw "Reference audio conversion failed."
}

Write-Host "Prepared private 24 kHz mono PCM WAV: $OutputPath"
Write-Host "Keep this file and its transcript local; do not commit or upload it."
