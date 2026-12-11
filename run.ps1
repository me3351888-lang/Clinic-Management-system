$java = "C:\Program Files\Android\Android Studio\jbr\bin\java.exe"
if (-not (Test-Path $java)) {
    $java = "java"
}
if (-not (Test-Path "out")) {
    & "$PSScriptRoot\build.ps1"
}
& $java -cp "out;lib\*" com.clinic.Main
