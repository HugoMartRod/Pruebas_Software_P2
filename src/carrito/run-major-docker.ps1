param(
    [ValidateSet('generate','smoke','analyze','shell')]
    [string]$Mode = 'smoke'
)

$ErrorActionPreference = 'Stop'
$Image = if ($env:MAJOR_DOCKER_IMAGE) { $env:MAJOR_DOCKER_IMAGE } else { 'carrito-major:3.0.1-jdk11' }
$ProjectDir = if ($env:MAJOR_PROJECT_DIR) { $env:MAJOR_PROJECT_DIR } else { (Get-Location).Path }
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw 'Docker is not installed or docker.exe is not in PATH.'
}
docker info *> $null
if ($LASTEXITCODE -ne 0) { throw 'Docker Desktop/daemon is not running.' }

docker image inspect $Image *> $null
if ($LASTEXITCODE -ne 0) {
    & "$ScriptDir\build-major-docker.bat"
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

docker run --rm -it -v "${ProjectDir}:/workspace" -w /workspace $Image $Mode
exit $LASTEXITCODE
