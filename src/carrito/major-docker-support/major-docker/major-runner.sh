#!/usr/bin/env bash
set -euo pipefail

MODE="${1:-smoke}"
PROJECT_DIR="${PROJECT_DIR:-/workspace}"

fail() {
    echo "ERROR: $*" >&2
    exit 1
}

case "$MODE" in
    generate|smoke|analyze) ;;
    shell)
        exec bash
        ;;
    *)
        echo "Usage: major-runner {generate|smoke|analyze|shell}" >&2
        exit 2
        ;;
esac

[[ -d "$PROJECT_DIR" ]] || fail "Project directory does not exist: $PROJECT_DIR"
cd "$PROJECT_DIR"

[[ -f pom.xml ]] || fail "No pom.xml found in $PROJECT_DIR. Mount the carrito project root at /workspace."
[[ -x "$JAVA_HOME/bin/javac" ]] || fail "JAVA_HOME is invalid: $JAVA_HOME"
[[ -x "$MAJOR_HOME/bin/mmlc" ]] || fail "Major mmlc not found under $MAJOR_HOME/bin"
[[ -x "$MAJOR_HOME/bin/ant" ]] || fail "Major Ant wrapper not found under $MAJOR_HOME/bin"

JAVAC_VERSION="$($JAVA_HOME/bin/javac -version 2>&1)"
case "$JAVAC_VERSION" in
    "javac 11"*) ;;
    *) fail "This container expects JDK 11; found: $JAVAC_VERSION" ;;
esac

# Preferred layout used by the assignment package. A legacy root-level layout
# is also accepted so the container remains useful with earlier revisions.
if [[ -f resources/major/carrito.mml && -f resources/major/build-major.xml ]]; then
    MML_SRC="resources/major/carrito.mml"
    MML_BIN="resources/major/carrito.mml.bin"
    BUILD_FILE="resources/major/build-major.xml"
elif [[ -f carrito.mml && -f build-major.xml ]]; then
    echo "WARNING: using legacy root-level Major resources." >&2
    MML_SRC="carrito.mml"
    MML_BIN="carrito.mml.bin"
    BUILD_FILE="build-major.xml"
else
    fail "Cannot find Major resources. Expected resources/major/{carrito.mml,build-major.xml}."
fi

find_jar() {
    local pattern="$1"
    find "$MAJOR_HOME/lib" -type f -name "$pattern" -print -quit 2>/dev/null || true
}

MAJOR_JAR_PATH="${MAJOR_JAR:-}"
if [[ -z "$MAJOR_JAR_PATH" ]]; then
    MAJOR_JAR_PATH="$(find_jar 'major.jar')"
fi
if [[ -z "$MAJOR_JAR_PATH" ]]; then
    MAJOR_JAR_PATH="$(find "$MAJOR_HOME/lib" -type f -name 'major-*.jar' ! -name '*rt*.jar' -print -quit 2>/dev/null || true)"
fi
[[ -f "$MAJOR_JAR_PATH" ]] || fail "Could not locate major.jar in $MAJOR_HOME/lib"

JUNIT_JAR_PATH="${JUNIT4_JAR:-}"
if [[ -z "$JUNIT_JAR_PATH" ]]; then
    JUNIT_JAR_PATH="$(find_jar 'junit-4*.jar')"
fi
[[ -f "$JUNIT_JAR_PATH" ]] || fail "Could not locate a JUnit 4 jar in $MAJOR_HOME/lib"

HAMCREST_JAR_PATH="${HAMCREST_JAR:-}"
if [[ -z "$HAMCREST_JAR_PATH" ]]; then
    HAMCREST_JAR_PATH="$(find_jar 'hamcrest*.jar')"
fi
[[ -f "$HAMCREST_JAR_PATH" ]] || fail "Could not locate a Hamcrest jar in $MAJOR_HOME/lib"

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
    echo "Major ${MAJOR_VERSION:-3.0.1} - compiling MML configuration"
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
        echo "Results: target/major/results/"
        echo "Exported source mutants: target/major/exported-mutants/"
        ;;
    analyze)
        [[ -d test-major ]] || fail "Missing test-major/ compatibility suite."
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
esac
