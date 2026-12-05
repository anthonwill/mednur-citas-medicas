@echo off
REM ============================================================
REM backup_citas_medicas.bat
REM Script de respaldo automatizado - MEDNUR Equipetrol
REM Genera dump con fecha y hora en el nombre del archivo
REM ============================================================
SET MYSQL_BIN=C:\Program Files\MySQL\MySQL Server 8.0\bin
SET DB_USER=root
SET DB_PASS=847223NUR2026$
SET DB_NAME=db_mednur_equipetrol
SET BACKUP_DIR=%~dp0output

REM Crear directorio de backups si no existe
IF NOT EXIST "%BACKUP_DIR%" mkdir "%BACKUP_DIR%"

REM Generar nombre de archivo con fecha y hora (compatible Windows 10/11)
FOR /f "delims=" %%I in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd_HHmmss"') do set TIMESTAMP=%%I
SET FILENAME=%BACKUP_DIR%\mednur_backup_%TIMESTAMP%.sql

echo.
echo ============================================================
echo   MEDNUR - Respaldo Automatizado de Base de Datos
echo   Fecha/Hora: %DATE% %TIME%
echo   Archivo: %FILENAME%
echo ============================================================
echo.

REM Ejecutar mysqldump con todas las opciones
"%MYSQL_BIN%\mysqldump.exe" ^
    --user=%DB_USER% ^
    --password=%DB_PASS% ^
    --host=localhost ^
    --port=3306 ^
    --databases %DB_NAME% ^
    --single-transaction ^
    --routines ^
    --triggers ^
    --events ^
    --add-drop-database ^
    --add-drop-table ^
    --create-options ^
    --complete-insert ^
    --hex-blob ^
    --default-character-set=utf8mb4 ^
    --result-file="%FILENAME%" ^
    2>"%BACKUP_DIR%\backup_error_%TIMESTAMP%.log"

IF %ERRORLEVEL% EQU 0 (
    echo [OK] Respaldo completado exitosamente.
    echo [OK] Archivo generado: %FILENAME%
    FOR %%F in ("%FILENAME%") DO echo [OK] Tamano: %%~zF bytes
    DEL "%BACKUP_DIR%\backup_error_%TIMESTAMP%.log" 2>nul
) ELSE (
    echo [ERROR] El respaldo fallo. Revise el log:
    echo         %BACKUP_DIR%\backup_error_%TIMESTAMP%.log
)

REM Limpiar backups de mas de 30 dias
echo.
echo [INFO] Eliminando backups de mas de 30 dias...
forfiles /p "%BACKUP_DIR%" /m "mednur_backup_*.sql" /d -30 /c "cmd /c del @path" 2>nul

echo.
echo Proceso de respaldo finalizado: %DATE% %TIME%
IF /I NOT "%1"=="--no-pause" pause
