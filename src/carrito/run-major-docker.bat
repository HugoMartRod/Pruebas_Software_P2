@echo off
setlocal
set "MODE=%~1"
if "%MODE%"=="" set "MODE=smoke"
set "IMAGE=carrito-major:3.0.1-jdk11"
if not "%MAJOR_DOCKER_IMAGE%"=="" set "IMAGE=%MAJOR_DOCKER_IMAGE%"
set "PROJECT_DIR=%CD%"
if not "%MAJOR_PROJECT_DIR%"=="" set "PROJECT_DIR=%MAJOR_PROJECT_DIR%"

if /I not "%MODE%"=="generate" if /I not "%MODE%"=="smoke" if /I not "%MODE%"=="analyze" if /I not "%MODE%"=="shell" (
  echo Usage: %~nx0 ^{generate^|smoke^|analyze^|shell^}
  exit /b 2
)

where docker >nul 2>nul
if errorlevel 1 (
  echo ERROR: Docker is not installed or docker.exe is not in PATH.
  exit /b 1
)

docker info >nul 2>nul
if errorlevel 1 (
  echo ERROR: Docker Desktop/daemon is not running.
  exit /b 1
)

docker image inspect "%IMAGE%" >nul 2>nul
if errorlevel 1 (
  call "%~dp0build-major-docker.bat"
  if errorlevel 1 exit /b 1
)

docker run --rm -it -v "%PROJECT_DIR%:/workspace" -w /workspace "%IMAGE%" "%MODE%"
exit /b %ERRORLEVEL%
