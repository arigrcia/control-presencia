#!/usr/bin/env bash
set -euo pipefail

if [ $# -ne 1 ] || [ ! -f "$(dirname "$0")/../applications/$1/pom.xml" ]; then
  echo "Usage: bash automation/run-client.sh <clock-in-client|attendance-query-client|schedule-client>"
  exit 1
fi

CLIENT="$1"
PACKAGE="${CLIENT//-/}"

cd "$(dirname "$0")/.."
PROJECT="$(pwd -W 2>/dev/null || pwd)"
export MSYS_NO_PATHCONV=1

docker run --rm \
  -v "$PROJECT":/project \
  -v attendance-maven-repository:/root/.m2 \
  -w "/project/applications/$CLIENT" \
  maven:3.9-eclipse-temurin-26 mvn -B -q package -DskipTests dependency:copy-dependencies -DoutputDirectory=target/dependency

SEPARATOR=":"
case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) SEPARATOR=";" ;;
esac

cd "applications/$CLIENT"
java -cp "target/classes${SEPARATOR}target/dependency/*" "software.ulpgc.attendance.$PACKAGE.infrastructure.Main"