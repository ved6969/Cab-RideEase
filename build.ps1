param([switch]$Package)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $sources = (Get-ChildItem src/main/java -Recurse -Filter *.java -File).FullName
    $tests = Get-ChildItem src/test/java -Recurse -Filter *.java -File
    $testSources = $tests.FullName
    javac --release 25 -encoding UTF-8 -Xlint:all -Werror -d out/main @sources
    if ($LASTEXITCODE) { throw 'Main compilation failed' }
    javac --release 25 -encoding UTF-8 -Xlint:all -Werror -cp out/main -d out/test @testSources
    if ($LASTEXITCODE) { throw 'Test compilation failed' }
    foreach ($test in ($tests | Where-Object Name -Like '*Test.java' | Sort-Object FullName)) {
        $class = ($test.FullName.Substring((Resolve-Path src/test/java).Path.Length + 1) -replace '\.java$','') -replace '[\\/]', '.'
        Write-Output $class
        java "-Djava.awt.headless=true" -ea -cp "out/main;out/test" $class
        if ($LASTEXITCODE) { throw "Failed: $class" }
    }
    if ($Package) {
        jar --create --file out/RideEase.jar --main-class com.rideease.Main -C out/main .
        if ($LASTEXITCODE) { throw 'Packaging failed' }
    }
} finally {
    Pop-Location
}
