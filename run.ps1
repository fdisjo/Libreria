$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

New-Item -ItemType Directory -Force -Path "lib","data","out","dist" | Out-Null

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
  Write-Error "No se encontro 'java' en PATH. Instala Java 17 (JDK/JRE) o configura JAVA_HOME/PATH."
}

$sqliteJar = Get-ChildItem -Path "lib" -Filter "sqlite-jdbc-*.jar" | Select-Object -First 1
if (-not $sqliteJar) {
  Write-Error "Falta el driver SQLite en /lib. Se esperaba: lib/sqlite-jdbc-*.jar"
}

$slf4jApi = Get-ChildItem -Path "lib" -Filter "slf4j-api-*.jar" | Select-Object -First 1
if (-not $slf4jApi) {
  Write-Error "Falta slf4j-api en /lib. Se esperaba: lib/slf4j-api-*.jar"
}

$appJar = Join-Path "dist" "CRUD-Libreria.jar"
if (Test-Path $appJar) {
  Write-Host "Iniciando..."
  & java -cp "lib/*;$appJar" "app.Main"
  exit $LASTEXITCODE
}

if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
  Write-Error "No se encontro 'javac' en PATH. Instala Java 17 JDK o usa el JAR ya compilado en dist/."
}
if (-not (Get-Command jar -ErrorAction SilentlyContinue)) {
  Write-Error "No se encontro 'jar' en PATH. Instala Java 17 JDK o usa el JAR ya compilado en dist/."
}

$sourcesFile = Join-Path "out" "sources.txt"
$sources =
  Get-ChildItem -Path "src" -Recurse -Filter "*.java" |
  ForEach-Object { '"' + ( $_.FullName -replace '\\','/' ) + '"' }

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllLines($sourcesFile, $sources, $utf8NoBom)

Write-Host "Compilando..."
& javac -encoding UTF-8 -cp "lib/*" -d "out" "@$sourcesFile"

Write-Host "Empaquetando..."
& jar --create --file "dist/CRUD-Libreria.jar" --main-class "app.Main" -C "out" "app"

Write-Host "Iniciando..."
& java -cp "lib/*;dist/CRUD-Libreria.jar" "app.Main"
