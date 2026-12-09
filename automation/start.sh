#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
if [ ! -f .env ]; then
  echo "Missing .env: copy .env.example to .env and set POSTGRES_PASSWORD"
  exit 1
fi
docker compose up --build -d
docker compose ps