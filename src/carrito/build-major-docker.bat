@echo off
setlocal
set "IMAGE=carrito-major:3.0.1-jdk11"
if not "%MAJOR_DOCKER_IMAGE%"=="" set "IMAGE=%MAJOR_DOCKER_IMAGE%"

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

echo Building %IMAGE% ...
docker build -t "%IMAGE%" -f "%~dp0major-docker-support\major-docker\Dockerfile" "%~dp0major-docker-support\major-docker"
exit /b %ERRORLEVEL%
