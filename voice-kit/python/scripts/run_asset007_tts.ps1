param(
    [string]$Text = "नमस्ते! मैं जार्विस हूँ। मैं आपकी सहायता के लिए तैयार हूँ।"
)

$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

$ProjectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$VenvPython = Join-Path $ProjectRoot ".venv-indicf5\Scripts\python.exe"
$DemoScript = Join-Path $ProjectRoot "examples\hello_jarvis_indicf5.py"
$ModelDir = Join-Path $ProjectRoot "models\IndicF5"
$ReferenceAudio = Join-Path $ProjectRoot "private_voice\ASSET-007-reference.wav"
$OutputAudio = Join-Path $ProjectRoot "output\JARVIS-ASSET-007-basic-test.wav"

foreach ($Required in @($VenvPython, $DemoScript, (Join-Path $ModelDir "config.json"), (Join-Path $ModelDir "model.safetensors"), $ReferenceAudio)) {
    if (-not (Test-Path -LiteralPath $Required)) {
        throw "Required local TTS file is missing: $Required. Run the setup/download/reference-preparation steps first."
    }
}

& $VenvPython $DemoScript --model-dir $ModelDir --reference-audio $ReferenceAudio --output $OutputAudio --text $Text --device cpu --cpu-threads 4 --confirm-speaker-permission --confirm-model-terms

if ($LASTEXITCODE -ne 0) {
    throw "Local ASSET-007 TTS demo failed with exit code $LASTEXITCODE."
}

Write-Host "Generated WAV: $OutputAudio"
