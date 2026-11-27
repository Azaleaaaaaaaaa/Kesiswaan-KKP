@echo off
setlocal
set "DIR=%~dp0"
if "%DIR:~-1%"=="\" set "DIR=%DIR:~0,-1%"

set "WRAPPER_JAR=%DIR%\.mvn\wrapper\maven-wrapper.jar"

if not exist "%WRAPPER_JAR%" (
    echo [ERROR] Maven wrapper jar tidak ditemukan di %WRAPPER_JAR%
    exit /b 1
)

java "-Dmaven.multiModuleProjectDirectory=%DIR%" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*