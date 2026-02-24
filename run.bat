@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

if not exist "lib" mkdir "lib" >NUL 2>NUL
if not exist "data" mkdir "data" >NUL 2>NUL
if not exist "dist" mkdir "dist" >NUL 2>NUL

where java >NUL 2>NUL
if errorlevel 1 (
  call :fail "No se encontro 'java' en PATH. Instala Java 17 (JDK/JRE) o configura JAVA_HOME/PATH."
)

set "SQLITE_JAR="
for %%f in ("lib\sqlite-jdbc-*.jar") do set "SQLITE_JAR=%%~ff"

if "%SQLITE_JAR%"=="" (
  call :fail "Falta el driver SQLite en /lib. Se esperaba: lib\\sqlite-jdbc-*.jar"
)

set "SLF4J_API_JAR="
for %%f in ("lib\slf4j-api-*.jar") do set "SLF4J_API_JAR=%%~ff"

if "%SLF4J_API_JAR%"=="" (
  call :fail "Falta slf4j-api en /lib. Se esperaba: lib\\slf4j-api-*.jar"
)

set "APP_JAR=dist\CRUD-Libreria.jar"
if exist "%APP_JAR%" goto :run

echo No se encontro "%APP_JAR%". Se intentara compilar y generarlo...

where javac >NUL 2>NUL
if errorlevel 1 (
  call :fail "No se encontro 'javac' en PATH. Instala Java 17 JDK o usa el JAR ya compilado en dist\\."
)

where jar >NUL 2>NUL
if errorlevel 1 (
  call :fail "No se encontro 'jar' en PATH. Instala Java 17 JDK o usa el JAR ya compilado en dist\\."
)

if not exist "out" mkdir "out" >NUL 2>NUL

> "out\sources.txt" (
  for /r "src" %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!"
  )
)

echo Compilando...
javac -encoding UTF-8 -cp "lib/*" -d "out" @"out\sources.txt"
if errorlevel 1 (
  echo.
  call :fail "Fallo la compilacion. Revisa el mensaje anterior."
)

:package
echo Empaquetando...
jar --create --file "%APP_JAR%" --main-class app.Main -C out app
if errorlevel 1 (
  echo.
  call :fail "Fallo el empaquetado del JAR. Revisa el mensaje anterior."
)

:run
echo Iniciando...
java -cp "lib/*;%APP_JAR%" app.Main
if errorlevel 1 (
  echo.
  call :fail "La aplicacion se cerro con error. Revisa el mensaje anterior."
)
exit /b 0

:fail
echo.
echo ERROR: %~1
echo.
echo Sugerencia: ejecuta este archivo desde una terminal para ver el detalle.
echo (cmd)  cd /d "%~dp0" ^&^& run.bat
echo.
pause
exit /b 1
