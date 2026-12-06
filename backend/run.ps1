$ErrorActionPreference = "Stop"
if (-not $env:JAVA_HOME -or -not (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
    $candidates = @(
        "C:\Program Files\Microsoft\jdk-21.0.6.7-hotspot",
        "C:\Users\Tushar Yadav\.jdks\corretto-21.0.3"
    )
    foreach ($candidate in $candidates) {
        if (Test-Path "$candidate\bin\java.exe") {
            $env:JAVA_HOME = $candidate
            break
        }
    }
}
if ($env:JAVA_HOME) {
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}
Set-Location $PSScriptRoot
& .\gradlew.bat bootRun
