$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

$ProjectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$VenvRoot = Join-Path $ProjectRoot ".venv-indicf5"
$VenvPython = Join-Path $VenvRoot "Scripts\python.exe"

$PyLauncher = Get-Command "py" -ErrorAction SilentlyContinue
if (-not $PyLauncher) {
    throw "Python Launcher (py.exe) was not found. Install Python 3.10 x64 alongside Python 3.12; do not remove Python 3.12."
}

$PythonMinor = & $PyLauncher.Source -3.10 -c "import sys; print(f'{sys.version_info.major}.{sys.version_info.minor}')"
if ($LASTEXITCODE -ne 0 -or $PythonMinor.Trim() -ne "3.10") {
    throw "Python 3.10 was not found. IndicF5's official installation guide uses Python 3.10. Your existing Python 3.12 can remain installed."
}

if (-not (Get-Command "git" -ErrorAction SilentlyContinue)) {
    throw "Git was not found. The official IndicF5 install command retrieves its package from the upstream Git repository."
}

if (-not (Test-Path $VenvPython)) {
    & $PyLauncher.Source -3.10 -m venv $VenvRoot
    if ($LASTEXITCODE -ne 0) { throw "Could not create the isolated Python 3.10 environment." }
}

& $VenvPython -m pip install --upgrade pip
if ($LASTEXITCODE -ne 0) { throw "pip upgrade failed." }

& $VenvPython -m pip install "git+https://github.com/ai4bharat/IndicF5.git"
if ($LASTEXITCODE -ne 0) { throw "IndicF5 package installation failed. Review the pip error before retrying." }

& $VenvPython -m pip install -e $ProjectRoot
if ($LASTEXITCODE -ne 0) { throw "JARVIS Voice Kit editable install failed." }

& $VenvPython -m pip install --upgrade huggingface_hub
if ($LASTEXITCODE -ne 0) { throw "Hugging Face CLI package installation failed." }

& $VenvPython -c "import numpy, soundfile, torch, torchaudio, transformers; print('IndicF5 runtime imports: OK'); print('torch', torch.__version__); print('transformers', transformers.__version__)"
if ($LASTEXITCODE -ne 0) { throw "One or more IndicF5 runtime imports failed." }

Write-Host ""
Write-Host "SETUP COMPLETE. Model weights have NOT been downloaded yet."
Write-Host "Next: .\scripts\download_indicf5_model.ps1"
