@echo off
REM ============================================================
REM compile.bat - Compila el proyecto MEDNUR con javac + lib/*.jar
REM ============================================================
SETLOCAL ENABLEDELAYEDEXPANSION
cd /d "%~dp0"

IF NOT EXIST out mkdir out

echo [INFO] Buscando archivos fuente Java en src\...
dir /s /B src\*.java > sources.txt

echo [INFO] Compilando con JDK y librerias en lib\...
javac -encoding UTF-8 -d out -cp "lib\*" @sources.txt
SET RESULT=%ERRORLEVEL%

del sources.txt 2>nul

IF %RESULT% EQU 0 (
    echo [OK] Compilacion exitosa. Clases generadas en carpeta out\
) ELSE (
    echo [ERROR] Fallo la compilacion. Revise los mensajes anteriores.
)
exit /b %RESULT%
