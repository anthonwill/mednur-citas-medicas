@echo off
REM ============================================================
REM run.bat - Ejecuta el Sistema de Gestion de Citas MEDNUR
REM ============================================================
cd /d "%~dp0"

IF NOT EXIST out\com\mednur\Main.class (
    echo [INFO] Proyecto no compilado. Ejecutando compile.bat...
    call compile.bat
    IF ERRORLEVEL 1 exit /b 1
)

echo [INFO] Iniciando Sistema de Gestion de Citas Medicas - Clinica MEDNUR Equipetrol...
java -Dfile.encoding=UTF-8 -cp "out;lib\*" com.mednur.Main %*
