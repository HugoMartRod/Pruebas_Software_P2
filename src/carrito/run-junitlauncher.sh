#!/usr/bin/env bash
set -euo pipefail

mvn -Pjunit6 test-compile exec:java \
  -Dexec.classpathScope=test \
  -Dexec.mainClass=carrito.launcher.LanzadorJUnitCLI \
  -Dexec.args="carrito.CarritoCompraManualTest"