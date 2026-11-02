FROM eclipse-temurin:11-jdk-jammy

ARG DEBIAN_FRONTEND=noninteractive
ARG MAJOR_VERSION=3.0.1
ARG MAJOR_URL=https://mutation-testing.org/downloads/files/major-3.0.1_jre11.zip

ENV MAJOR_HOME=/opt/major \
    JAVA_HOME=/opt/java/openjdk
ENV PATH="${MAJOR_HOME}/bin:${JAVA_HOME}/bin:${PATH}"

SHELL ["/bin/bash", "-o", "pipefail", "-c"]

RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates curl unzip \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir -p /tmp/major-extract \
    && curl -fL --retry 3 --retry-delay 2 "$MAJOR_URL" -o /tmp/major.zip \
    && unzip -q /tmp/major.zip -d /tmp/major-extract \
    && mmlc_path="$(find /tmp/major-extract -type f -path '*/bin/mmlc' -print -quit)" \
    && test -n "$mmlc_path" \
    && major_dir="$(dirname "$(dirname "$mmlc_path")")" \
    && rm -rf "$MAJOR_HOME" \
    && mv "$major_dir" "$MAJOR_HOME" \
    && chmod -R a+rX "$MAJOR_HOME" \
    && chmod +x "$MAJOR_HOME"/bin/* \
    && rm -rf /tmp/major.zip /tmp/major-extract \
    && javac -version \
    && test -x "$MAJOR_HOME/bin/mmlc" \
    && test -x "$MAJOR_HOME/bin/ant" \
    && "$MAJOR_HOME/bin/ant" -version

COPY major-runner.sh /usr/local/bin/major-runner
RUN chmod +x /usr/local/bin/major-runner

WORKDIR /workspace
ENTRYPOINT ["/usr/local/bin/major-runner"]
CMD ["smoke"]
