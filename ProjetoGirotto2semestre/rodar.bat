@echo off
setlocal

if "%JFX%"=="" set "JFX=%~dp0lib\javafx-sdk-win"

if not exist "%JFX%\lib" (
    echo [ERRO] JavaFX nao encontrado em: "%JFX%"
    pause
    exit /b 1
)

where javac >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERRO] O comando "javac" nao foi encontrado no PATH.
    echo Instale o JDK e tente novamente.
    pause
    exit /b 1
)

if not exist "%~dp0out" mkdir "%~dp0out"

echo Compilando o projeto...
javac --module-path "%JFX%\lib" --add-modules javafx.controls,javafx.fxml -d "%~dp0out" "%~dp0src\*.java" "%~dp0src\ui\*.java"

if %errorlevel% neq 0 (
    echo.
    echo [ERRO] Falha na compilacao. Verifique os erros acima.
    pause
    exit /b 1
)

echo Iniciando o programa...
java --module-path "%JFX%\lib" --add-modules javafx.controls,javafx.fxml -cp "%~dp0out;%~dp0resources" MainApp

if %errorlevel% neq 0 (
    echo.
    echo [ERRO] O programa encerrou com erro.
    pause
)

endlocal