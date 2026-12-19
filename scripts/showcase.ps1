# Launch the Kitted Out showcase client on DISPLAY6 with BEI and SMWTI loaded.
$ErrorActionPreference = "Stop"

$repo = Split-Path -Parent $PSScriptRoot
$modDir = Join-Path $repo "neoforge-26.3"
$runDir = Join-Path $modDir "run"
$modsDir = Join-Path $runDir "mods"

powershell -NoProfile -File "C:\Users\casey\.claude\tools\who-owns-minecraft.ps1"

New-Item -ItemType Directory -Force -Path $modsDir | Out-Null
Remove-Item "$modsDir\bei-*.jar","$modsDir\smwti-*.jar" -ErrorAction SilentlyContinue
Copy-Item "H:\Minecraft Projects\BEI\versions\mc26.3\neoforge\build\libs\bei-neoforge-26.3-2026.12.2.jar" $modsDir
Copy-Item "H:\Minecraft Projects\SMWTI\versions\mc26.3\neoforge\build\libs\smwti-neoforge-26.3-2026.11.7.jar" $modsDir

python "$env:USERPROFILE\.claude\tools\showcase-options.py" $runDir

Push-Location $modDir
try {
    Start-Process -FilePath (Join-Path $modDir "gradlew.bat") -ArgumentList "runClient","-PdevTools","-Pshowcase","--no-daemon" -WorkingDirectory $modDir | Out-Null
} finally {
    Pop-Location
}

powershell -NoProfile -File "C:\Users\casey\.claude\tools\place-window.ps1" -Session "KittedOut" -Wait 60
