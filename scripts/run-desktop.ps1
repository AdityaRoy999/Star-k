$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$SourceRoot = Join-Path $ProjectRoot "desktop\src\main\java"
$TargetRoot = Join-Path $ProjectRoot "desktop\target\classes"
$MainClass = "com.example.constellation.client.ConstellationClientApp"

New-Item -ItemType Directory -Force -Path $TargetRoot | Out-Null
$Sources = Get-ChildItem -Path $SourceRoot -Recurse -Filter *.java | ForEach-Object { $_.FullName }

if (-not $Sources) {
    throw "No Java sources found under $SourceRoot"
}

javac -encoding UTF-8 -d $TargetRoot $Sources
java -cp $TargetRoot $MainClass
