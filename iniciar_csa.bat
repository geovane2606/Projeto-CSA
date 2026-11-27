@echo off
cd /d "%~dp0"
chcp 65001 >nul
echo ==========================================================
echo   Compilando e iniciando Sistema de CRUD(CSA)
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
echo Iniciando Servidor da Aplicacao CSA (porta 8090) e Sistema de CRUD(CSA)...
start /b "" "%JAVA_CMD%" -Dfile.encoding=UTF-8 -cp "bin;lib/*" br.edu.csa.MainServer >nul 2>&1
"%JAVA_CMD%" -Dfile.encoding=UTF-8 -cp "bin;lib/*" br.edu.csa.ui.CsaDesktopApp
