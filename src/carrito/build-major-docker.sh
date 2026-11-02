#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
IMAGE="${MAJOR_DOCKER_IMAGE:-carrito-major:3.0.1-jdk11}"
command -v docker >/dev/null 2>&1 || { echo "ERROR: Docker is not installed." >&2; exit 1; }
docker info >/dev/null 2>&1 || { echo "ERROR: Docker daemon is not running." >&2; exit 1; }
echo "Building $IMAGE ..."
docker build -t "$IMAGE" -f "$SCRIPT_DIR/major-docker-support/major-docker/Dockerfile" "$SCRIPT_DIR/major-docker-support/major-docker"
echo "Built $IMAGE"
