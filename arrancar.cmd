@echo off
rem Arranca la Music API en http://localhost:8080/api/v1
rem Busca un JDK 21 o superior aunque el "java" del PATH sea antiguo.
setlocal enabledelayedexpansion
cd /d "%~dp0"

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    call :version "%JAVA_HOME%"
    if !JAVA_MAJOR! GEQ 21 goto run
)

set "JAVA_HOME="
for /d %%D in ("C:\Program Files\Java\jdk*" "C:\Program Files\Eclipse Adoptium\jdk*" "C:\Program Files\Microsoft\jdk*" "C:\Program Files\Zulu\zulu*" "%USERPROFILE%\.jdks\*") do (
    if exist "%%~D\bin\javac.exe" (
        call :version "%%~D"
        if !JAVA_MAJOR! GEQ 21 set "JAVA_HOME=%%~D"
    )
)

if not defined JAVA_HOME (
    echo No se ha encontrado un JDK 21 o superior. Instala uno o define JAVA_HOME.
    exit /b 1
)

:run
echo Usando JDK: %JAVA_HOME%
echo API en http://localhost:8080/api/v1  ^(Ctrl+C para detenerla^)
call "%~dp0mvnw.cmd" spring-boot:run
exit /b %ERRORLEVEL%

:version
rem Lee la version del fichero "release" del JDK, p. ej. JAVA_VERSION="21.0.12"
set "JAVA_MAJOR=0"
if not exist "%~1\release" exit /b 0
for /f "tokens=2 delims==" %%V in ('findstr /b "JAVA_VERSION=" "%~1\release"') do (
    for /f "tokens=1 delims=." %%M in (%%V) do set "JAVA_MAJOR=%%M"
)
exit /b 0
