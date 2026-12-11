$ErrorActionPreference = "Stop"
$javac = "C:\Program Files\Android\Android Studio\jbr\bin\javac.exe"
if (-not (Test-Path $javac)) {
    $javac = "javac"
}
New-Item -ItemType Directory -Force -Path "out" | Out-Null
$sources = Get-ChildItem -Path "src" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
& $javac -encoding UTF-8 -cp "lib\*" -d "out" $sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}
Write-Host "Build succeeded: $($sources.Count) Java files compiled to out\"
