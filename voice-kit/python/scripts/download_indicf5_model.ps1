$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

$ProjectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$HfExe = Join-Path $ProjectRoot ".venv-indicf5\Scripts\hf.exe"
$ModelDir = Join-Path $ProjectRoot "models\IndicF5"
$ModelRevision = "fb652a96e508091045890dae5bb99fe511facbcf"

if (-not (Test-Path $HfExe)) {
    throw "The isolated HF CLI is missing. Run .\scripts\setup_indicf5_windows.ps1 first."
}

if ((Test-Path (Join-Path $ModelDir "config.json")) -and (Test-Path (Join-Path $ModelDir "model.safetensors"))) {
    Write-Host "IndicF5 model files already exist at $ModelDir. No files were changed."
    exit 0
}

Write-Host "Downloading the pinned public model revision. This is a one-time model-file download, not a speech API call."
New-Item -ItemType Directory -Force -Path $ModelDir | Out-Null
$DownloadArgs = @("download", "ai4bharat/IndicF5", "--revision", $ModelRevision, "--local-dir", $ModelDir)
& $HfExe @DownloadArgs
if ($LASTEXITCODE -ne 0) {
    throw "Model download failed. Open the model card and review any access conditions. If the repo requires authentication, run .\.venv-indicf5\Scripts\hf.exe auth login locally, then rerun this script. Never paste a token into Git or chat."
}

if (-not (Test-Path (Join-Path $ModelDir "config.json")) -or -not (Test-Path (Join-Path $ModelDir "model.safetensors"))) {
    throw "The downloaded directory is incomplete: config.json or model.safetensors is missing."
}

Write-Host "IndicF5 files downloaded to $ModelDir"
Write-Host "Subsequent synthesis uses local_files_only and offline environment flags."
