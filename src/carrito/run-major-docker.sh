#!/usr/bin/env bash
set -euo pipefail
MODE="${1:-smoke}"
IMAGE="${MAJOR_DOCKER_IMAGE:-carrito-major:3.0.1-jdk11}"
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="${MAJOR_PROJECT_DIR:-$PWD}"

case "$MODE" in generate|smoke|analyze|shell) ;; *) echo "Usage: $0 {generate|smoke|analyze|shell}" >&2; exit 2 ;; esac
command -v docker >/dev/null 2>&1 || { echo "ERROR: Docker is not installed." >&2; exit 1; }
docker info >/dev/null 2>&1 || { echo "ERROR: Docker daemon is not running." >&2; exit 1; }
if ! docker image inspect "$IMAGE" >/dev/null 2>&1; then
    "$SCRIPT_DIR/build-major-docker.sh"
fi

ARGS=(--rm -it -v "$PROJECT_DIR:/workspace" -w /workspace)
# Avoid root-owned target/ files on Linux/macOS.
if command -v id >/dev/null 2>&1; then
    ARGS+=(--user "$(id -u):$(id -g)" -e HOME=/tmp)
fi

docker run "${ARGS[@]}" "$IMAGE" "$MODE"
