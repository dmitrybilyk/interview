#!/usr/bin/env bash
# Run a lesson file inside the container: ./run.sh _01_indexes/01_missing_index.sql
set -euo pipefail
cd "$(dirname "$0")"
if [ $# -eq 0 ]; then
  echo "usage: ./run.sh <topic>/<file>.sql      e.g. ./run.sh _01_indexes/01_missing_index.sql"
  exit 1
fi
docker compose exec -T db psql -U perf -d shop -v ON_ERROR_STOP=1 -X -f "/work/$1"
