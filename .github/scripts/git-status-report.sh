#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd -- "$SCRIPT_DIR/../.." && pwd)"
INIT_SCRIPT="$SCRIPT_DIR/git-statistic.init.gradle"

cd "$REPO_ROOT"
./gradlew --init-script "$INIT_SCRIPT" gitStatusReport
