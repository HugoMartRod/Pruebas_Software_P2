#!/usr/bin/env bash
set -euo pipefail

mvn -Pjunit6,minimut test-compile exec:java \
  -Dexec.classpathScope=test \
  -Dexec.mainClass=carrito.minimut.MiniMutJava