@echo off
setlocal EnableExtensions

rem ============================================================
rem LittleDarwin launcher for the carrito project
rem Run this file from the project root (where pom.xml is located).
rem It performs:
rem   1) baseline JUnit verification
rem   2) LittleDarwin mutation generation
rem   3) LittleDarwin mutant execution
rem Only CarritoCompra.java is mutated via whitelist.txt.
rem ============================================================

cd /d "%~dp0"

if not exist "pom.xml" (
    echo ERROR: pom.xml was not found in %CD%.
    echo Place this script in the root directory of the carrito project.
    exit /b 1
)

rem Prefer "python"; fall back to the Windows "py" launcher.
where python >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    set "PYTHON=python"
) else (
    where py >nul 2>nul
    if %ERRORLEVEL% NEQ 0 (
        echo ERROR: Python was not found in PATH.
        exit /b 1
    )
    set "PYTHON=py"
)

where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven ^(mvn^) was not found in PATH.
    exit /b 1
)

%PYTHON% -m littledarwin --help >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: LittleDarwin is not installed for this Python interpreter.
    echo Install it with:
    echo     %PYTHON% -m pip install littledarwin
    exit /b 1
)

if not exist "resources\littledarwin\whitelist.txt" (
    echo ERROR: resources\littledarwin\whitelist.txt was not found.
    exit /b 1
)

echo.
echo ============================================================
echo 1/3 - Baseline test execution
echo ============================================================
call mvn -Pjunit6 "-Dtest=CarritoCompra*Test" clean test
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: The original project does not pass its test suite.
    echo LittleDarwin will not be executed.
    exit /b 1
)

if exist "LittleDarwinResults" (
    echo.
    echo Removing previous LittleDarwinResults directory...
    rmdir /s /q "LittleDarwinResults"
)

echo.
echo ============================================================
echo 2/3 - Generating mutants for CarritoCompra.java
echo ============================================================
%PYTHON% -m littledarwin ^
    -m ^
    -p "src" ^
    -t "." ^
    --whitelist "resources\littledarwin\whitelist.txt"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: LittleDarwin mutation generation failed.
    exit /b 1
)

echo.
echo ============================================================
echo 3/3 - Executing the test suite against every mutant
echo ============================================================
%PYTHON% -m littledarwin ^
    -b ^
    -p "src" ^
    -t "." ^
    --timeout=120 ^
    -c "mvn,-Pjunit6,-Dtest=CarritoCompra*Test,clean,test"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: LittleDarwin build/execution phase failed.
    exit /b 1
)

echo.
echo ============================================================
echo LittleDarwin analysis completed.
echo Results:
echo     %CD%\LittleDarwinResults
echo Main reports:
echo     LittleDarwinResults\index.html
echo     LittleDarwinResults\report.txt
echo ============================================================
echo.

endlocal
exit /b 0
