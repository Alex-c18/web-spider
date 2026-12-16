$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

New-Item -ItemType Directory -Force -Path ".\out" | Out-Null
$javaFiles = @(Get-ChildItem ".\src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })

if ($javaFiles.Count -eq 0) {
    throw "No Java source files were found in src."
}

javac -encoding UTF-8 -d ".\out" $javaFiles
if ($LASTEXITCODE -ne 0) {
    throw "Java compilation failed."
}

java -cp ".\out" coursework.client.ClientMain
