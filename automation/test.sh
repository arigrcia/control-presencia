#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
PROJECT="$(pwd -W 2>/dev/null || pwd)"
export MSYS_NO_PATHCONV=1

for pom in applications/*/pom.xml; do
  name="$(basename "$(dirname "$pom")")"
  echo "Testing $name"
  docker run --rm \
    -v "$PROJECT":/project \
    -v attendance-maven-repository:/root/.m2 \
    -w "/project/applications/$name" \
    maven:3.9-eclipse-temurin-26 mvn -B test
done