@echo off
cd /d "%~dp0"
chcp 65001 >nul
echo ==========================================================
echo   Iniciando Aplicacao Web CSA conectada ao MySQL (csa_db)
echo ==========================================================
if not exist bin mkdir bin

set JAVAC_CMD=javac
set JAVA_CMD=java
if exist "database\oracleJdk-27\bin\javac.exe" (
    set "JAVAC_CMD=database\oracleJdk-27\bin\javac.exe"
    set "JAVA_CMD=database\oracleJdk-27\bin\java.exe"
)

"%JAVAC_CMD%" -encoding UTF-8 -cp "lib/*" -d bin src\br\edu\csa\exception\*.java src\br\edu\csa\model\*.java src\br\edu\csa\repository\*.java src\br\edu\csa\ui\*.java src\br\edu\csa\MainServer.java
if %errorlevel% neq 0 (
    echo Erro ao compilar o projeto Java.
    pause
    exit /b %errorlevel%
)

start "" "http://localhost:8090"
"%JAVA_CMD%" -Dfile.encoding=UTF-8 -cp "bin;lib/*" br.edu.csa.MainServer
