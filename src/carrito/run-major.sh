#!/usr/bin/env bash
set -euo pipefail

# Major launcher for the carrito project.
#
# Usage:
#   ./run-major.sh generate   # generate/compile Major mutants only
#   ./run-major.sh smoke      # generate mutants + run infrastructure smoke tests
#   ./run-major.sh analyze    # run the final JUnit 4 mutation analysis
#
# Requirements:
#   - Major 3.0.1 (JRE/JDK 11 release)
#   - JAVA_HOME pointing to a JDK 11 installation
#   - MAJOR_HOME pointing to the extracted Major directory

MODE="${1:-smoke}"
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

fail() {
    echo "ERROR: $*" >&2
    exit 1
}

[[ -f pom.xml ]] || fail "Run this script from the carrito project root."
[[ -n "${MAJOR_HOME:-}" ]] || fail "MAJOR_HOME is not set. Example: export MAJOR_HOME=/opt/major"
[[ -n "${JAVA_HOME:-}" ]] || fail "JAVA_HOME is not set. Major 3.0.1 should be executed with JDK 11."
[[ -x "$JAVA_HOME/bin/javac" ]] || fail "JAVA_HOME does not contain an executable javac."
[[ -x "$MAJOR_HOME/bin/mmlc" ]] || fail "Cannot find $MAJOR_HOME/bin/mmlc"
[[ -x "$MAJOR_HOME/bin/ant" ]] || fail "Cannot find $MAJOR_HOME/bin/ant"

JAVAC_VERSION="$($JAVA_HOME/bin/javac -version 2>&1)"
case "$JAVAC_VERSION" in
    "javac 11"* ) ;;
    * ) fail "Major compatibility experiment requires JDK 11; found: $JAVAC_VERSION" ;;
esac

# Prefer explicit environment variables, otherwise discover the jars shipped
# with the Major distribution.
if [[ -n "${MAJOR_JAR:-}" ]]; then
    MAJOR_JAR_PATH="$MAJOR_JAR"
else
    MAJOR_JAR_PATH="$(find "$MAJOR_HOME/lib" -maxdepth 1 -type f -name 'major.jar' -print -quit 2>/dev/null || true)"
    if [[ -z "$MAJOR_JAR_PATH" ]]; then
        MAJOR_JAR_PATH="$(find "$MAJOR_HOME/lib" -maxdepth 1 -type f -name 'major-*.jar' ! -name '*rt*.jar' -print -quit 2>/dev/null || true)"
    fi
fi
[[ -f "$MAJOR_JAR_PATH" ]] || fail "Could not locate major.jar. Set MAJOR_JAR explicitly."

if [[ -n "${JUNIT4_JAR:-}" ]]; then
    JUNIT_JAR_PATH="$JUNIT4_JAR"
else
    JUNIT_JAR_PATH="$(find "$MAJOR_HOME/lib" -maxdepth 1 -type f -name 'junit-4*.jar' -print -quit 2>/dev/null || true)"
fi
[[ -f "$JUNIT_JAR_PATH" ]] || fail "Could not locate a JUnit 4 jar. Set JUNIT4_JAR explicitly."

if [[ -n "${HAMCREST_JAR:-}" ]]; then
    HAMCREST_JAR_PATH="$HAMCREST_JAR"
else
    HAMCREST_JAR_PATH="$(find "$MAJOR_HOME/lib" -maxdepth 1 -type f -name 'hamcrest*.jar' -print -quit 2>/dev/null || true)"
fi
[[ -f "$HAMCREST_JAR_PATH" ]] || fail "Could not locate a Hamcrest jar. Set HAMCREST_JAR explicitly."

MML_SRC="resources/major/carrito.mml"
MML_BIN="resources/major/carrito.mml.bin"
BUILD_FILE="resources/major/build-major.xml"

[[ -f "$MML_SRC" ]] || fail "Missing $MML_SRC"
[[ -f "$BUILD_FILE" ]] || fail "Missing $BUILD_FILE"

run_ant() {
    "$MAJOR_HOME/bin/ant" \
        -f "$BUILD_FILE" \
        -Dmajor.jar="$MAJOR_JAR_PATH" \
        -Djunit.jar="$JUNIT_JAR_PATH" \
        -Dhamcrest.jar="$HAMCREST_JAR_PATH" \
        "$@"
}

compile_mml() {
    echo
    echo "============================================================"
    echo "Compiling Major MML configuration"
    echo "============================================================"
    rm -f "$MML_BIN"
    "$MAJOR_HOME/bin/mmlc" "$MML_SRC" "$MML_BIN"
}

case "$MODE" in
    generate)
        compile_mml
        run_ant clean init compile.mutants
        ;;

    smoke)
        compile_mml
        run_ant clean init compile.mutants compile.tests test.smoke
        echo
        echo "Smoke validation completed."
        echo "Generated mutant metadata: target/major/results/mutants.log"
        echo "Exported source mutants:    target/major/exported-mutants/"
        ;;

    analyze)
        if grep -R -n '@Ignore' test-major/carrito/*MajorTest.java >/dev/null 2>&1; then
            echo "ERROR: the final Major compatibility suite still contains @Ignore." >&2
            echo "Port the completed JUnit 6 tests to test-major/ and remove @Ignore first." >&2
            exit 1
        fi
        compile_mml
        run_ant clean init compile.mutants compile.tests test.baseline mutation.test
        echo
        echo "Major mutation analysis completed."
        echo "Results: target/major/results/"
        ;;

    *)
        echo "Usage: $0 {generate|smoke|analyze}" >&2
        exit 2
        ;;
esac
