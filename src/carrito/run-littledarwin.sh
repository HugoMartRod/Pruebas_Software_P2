#!/usr/bin/env bash
set -euo pipefail

# ============================================================
# LittleDarwin launcher for the carrito project (Ubuntu/Linux)
#
# Place this file in the project root, next to pom.xml.
#
# Workflow:
#   1) Verify the original JUnit 6 test suite.
#   2) Remove previous LittleDarwinResults, if present.
#   3) Generate mutants for CarritoCompra.java.
#   4) Execute the selected JUnit tests against every mutant.
#
# Only CarritoCompra.java is mutated through:
#   resources/littledarwin/whitelist.txt
# ============================================================

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if [[ ! -f "pom.xml" ]]; then
    echo "ERROR: pom.xml was not found in:"
    echo "  $PWD"
    echo "Place this script in the root directory of the carrito project."
    exit 1
fi

if ! command -v python3 >/dev/null 2>&1; then
    echo "ERROR: python3 was not found in PATH."
    exit 1
fi

if ! command -v mvn >/dev/null 2>&1; then
    echo "ERROR: Maven (mvn) was not found in PATH."
    exit 1
fi

if ! python3 -m littledarwin --help >/dev/null 2>&1; then
    echo "ERROR: LittleDarwin is not installed for this Python interpreter."
    echo "Install it with:"
    echo "  python3 -m pip install littledarwin"
    exit 1
fi

WHITELIST="resources/littledarwin/whitelist.txt"

if [[ ! -f "$WHITELIST" ]]; then
    echo "ERROR: $WHITELIST was not found."
    exit 1
fi

echo
echo "============================================================"
echo "1/3 - Baseline test execution"
echo "============================================================"

mvn -Pjunit6 '-Dtest=CarritoCompra*Test' clean test

if [[ -d "LittleDarwinResults" ]]; then
    echo
    echo "Removing previous LittleDarwinResults directory..."
    rm -rf "LittleDarwinResults"
fi

echo
echo "============================================================"
echo "2/3 - Generating mutants for CarritoCompra.java"
echo "============================================================"

python3 -m littledarwin \
    -m \
    -p "src" \
    -t "." \
    --whitelist "$WHITELIST"

echo
echo "============================================================"
echo "3/3 - Executing the test suite against every mutant"
echo "============================================================"

python3 -m littledarwin \
    -b \
    -p "src" \
    -t "." \
    --timeout=120 \
    -c "mvn,-Pjunit6,-Dtest=CarritoCompra*Test,clean,test"

echo
echo "============================================================"
echo "LittleDarwin analysis completed."
echo "Results:"
echo "  $PWD/LittleDarwinResults"
echo
echo "Main reports:"
echo "  LittleDarwinResults/index.html"
echo "  LittleDarwinResults/report.txt"
echo "============================================================"
echo
