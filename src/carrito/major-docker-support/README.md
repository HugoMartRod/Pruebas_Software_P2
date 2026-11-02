# Major 3.0.1 in Docker for the `carrito` assignment

This bundle runs the Major mutation framework in a Linux container with **JDK 11** already configured. It is intended to avoid host-specific Java/WSL setup and works from:

- Windows with Docker Desktop using Linux containers;
- Linux with Docker Engine;
- macOS with Docker Desktop (although the assignment primarily targets Windows/Linux).

No Ubuntu WSL distribution, host JDK 11 installation, `JAVA_HOME`, or host `MAJOR_HOME` is required. The image downloads the official **Major 3.0.1 JRE/JDK 11 build** while it is built and installs it at `/opt/major`.

## Files in this bundle

```text
major-docker/
  Dockerfile
  major-runner.sh
../../build-major-docker.bat
../../build-major-docker.sh
../../run-major-docker.bat
../../run-major-docker.ps1
../../run-major-docker.sh
compose.major.yml
README.md
```

## Prerequisite

Install Docker:

- Windows: Docker Desktop, configured to use **Linux containers**.
- Linux: Docker Engine (or a compatible Docker installation).

Check:

```text
docker version
docker info
```

On Windows, you do **not** need a separate Ubuntu WSL distribution for this workflow. Docker Desktop may use WSL 2 internally, but Major, Bash and JDK 11 run inside the container image.

## 1. Build the image

### Windows Command Prompt

```bat
build-major-docker.bat
```

### Windows PowerShell

```powershell
docker build -t carrito-major:3.0.1-jdk11 `
  -f .\major-docker-support\major-docker\Dockerfile `
  .\major-docker-support\major-docker
```

### Linux

```bash
bash build-major-docker.sh
```

The build downloads Major 3.0.1 from:

```text
https://mutation-testing.org/downloads/files/major-3.0.1_jre11.zip
```

The resulting image is named:

```text
carrito-major:3.0.1-jdk11
```

Inside the image:

```text
JAVA_HOME=/opt/java/openjdk
MAJOR_HOME=/opt/major
```

## 2. Smoke validation

Run from the `carrito` project root.

### Windows Command Prompt

```bat
run-major-docker.bat smoke
```

### Windows PowerShell

```powershell
.\run-major-docker.ps1 smoke
```

### Linux

```bash
bash run-major-docker.sh smoke
```

This mounts the current `carrito` directory at `/workspace` and runs the same Major compatibility workflow as the assignment resources.

Expected outputs are written back to the host project under:

```text
target/major/results/
target/major/exported-mutants/
```

## 3. Generate mutants without running tests

Windows:

```bat
run-major-docker.bat generate
```

Linux:

```bash
bash run-major-docker.sh generate
```

## 4. Final mutation analysis

First complete the JUnit 4 compatibility tests under `test-major/` and remove every `@Ignore` from the final `*MajorTest.java` classes. Then run:

Windows:

```bat
run-major-docker.bat analyze
```

Linux:

```bash
bash run-major-docker.sh analyze
```

The runner intentionally refuses the final analysis while `@Ignore` remains in the final Major tests.

## 5. Open a diagnostic shell

Windows:

```bat
run-major-docker.bat shell
```

Linux:

```bash
bash run-major-docker.sh shell
```

Inside the container you can check:

```bash
java -version
javac -version
echo "$JAVA_HOME"
echo "$MAJOR_HOME"
$MAJOR_HOME/bin/mmlc --help
$MAJOR_HOME/bin/ant -version
```

Exit with:

```bash
exit
```

## 6. Docker Compose alternative

From the project root:

```text
docker compose -f major-docker-support/compose.major.yml build
```

Then:

```text
docker compose -f major-docker-support/compose.major.yml run --rm major smoke
docker compose -f major-docker-support/compose.major.yml run --rm major analyze
```

The shell/batch wrappers are generally preferable because the Linux wrapper maps the container process to the current user's UID/GID, preventing root-owned files under `target/`.

## Project layout expected by the container

Preferred layout:

```text
carrito/
  pom.xml
  src/
  test-major/
  resources/
    major/
      carrito.mml
      build-major.xml
```

For compatibility with earlier revisions, the runner also accepts `carrito.mml` and `build-major.xml` at the project root, but the `resources/major/` layout is recommended.

## Why Docker is useful here

The main assignment project can continue using Java 21 and JUnit 6 on the host. The Major experiment is isolated in a Java 11 container and uses the JUnit 4 compatibility suite required by the provided Ant/Major workflow. Therefore students do not need to alter the Java version of the main project or configure `MAJOR_HOME` on Windows/Linux.

## Troubleshooting

### `Cannot connect to the Docker daemon`

Start Docker Desktop (Windows) or the Docker service (Linux).

### Windows reports that Linux containers are unavailable

Switch Docker Desktop to Linux containers and retry.

### Major resources cannot be found

Run the wrapper from the `carrito` project root, i.e. the directory containing `pom.xml`.

### `@Ignore` error in `analyze`

This is intentional. Complete/port the final Major JUnit 4 suite and remove `@Ignore` before collecting the final mutation score.

### Build cannot download Major

Check Internet/proxy access to `mutation-testing.org`. The download URL can be overridden at build time:

```text
docker build \
  --build-arg MAJOR_URL=<alternative-url> \
  -t carrito-major:3.0.1-jdk11 \
  -f major-docker-support/major-docker/Dockerfile \
  major-docker-support/major-docker
```
