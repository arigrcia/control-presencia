#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
PROJECT="$(pwd -W 2>/dev/null || pwd)"
export MSYS_NO_PATHCONV=1

docker run --rm \
  -v "$PROJECT":/project \
  -v attendance-maven-repository:/root/.m2 \
  -w /project/applications/tracking-service \
  maven:3.9-eclipse-temurin-26 mvn -B -q package -DskipTests dependency:copy-dependencies -DoutputDirectory=target/dependency

SEPARATOR=":"
case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) SEPARATOR=";" ;;
esac

cd applications/tracking-service
java -cp "target/classes${SEPARATOR}target/dependency/*" software.ulpgc.attendance.trackingservice.infrastructure.Main