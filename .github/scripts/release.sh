#!/usr/bin/env bash
# Run the shared release script from ci-helpers. Use the pinned tag below.
# To test another version, set CI_HELPERS_URL to a URL or a file:// path.
set -euo pipefail

CI_HELPERS_TAG="v1.2.1"
url="${CI_HELPERS_URL:-https://raw.githubusercontent.com/Lekanich/ci-helpers/${CI_HELPERS_TAG}/intellij-plugin/scripts/release.sh}"

script="$(mktemp)"
trap 'rm -f "$script"' EXIT
curl --fail --silent --show-error --location "$url" --output "$script"
bash "$script" "$@"
