#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd -- "$SCRIPT_DIR/../.." && pwd)"
cd "$REPO_ROOT"

branch="$(git branch --show-current)"
if [[ "$branch" != "main" ]]; then
	printf "Error: Release from 'main', not from '%s'.\n" "$branch" >&2
	exit 1
fi

status="$(git status --porcelain --untracked-files=no)"
if [[ -n "$status" ]]; then
	printf 'Error: Commit or stash all other changes before release:\n%s\n' "$status" >&2
	exit 1
fi

if ! git fetch --quiet origin "$branch"; then
	printf "Error: Could not fetch 'origin/%s'.\n" "$branch" >&2
	exit 1
fi

version="$(./gradlew properties | sed -n 's/^pluginVersion:[[:space:]]*//p' | sed 's/[[:space:]]*$//')"
if [[ -z "$version" ]]; then
	printf 'Error: pluginVersion is missing from gradle.properties.\n' >&2
	exit 1
fi

tag="v$version"
if [[ -n "$(git tag --list "$tag")" ]]; then
	printf "Error: Git tag '%s' already exists.\n" "$tag" >&2
	exit 1
fi

if ! remote_tag="$(git ls-remote --tags origin "refs/tags/$tag")"; then
	printf "Error: Could not check remote Git tag '%s'.\n" "$tag" >&2
	exit 1
fi
if [[ -n "$remote_tag" ]]; then
	printf "Error: Git tag '%s' already exists on origin.\n" "$tag" >&2
	exit 1
fi

./gradlew patchChangelog

changelog_status="$(git status --porcelain -- CHANGELOG.md)"
if [[ -z "$changelog_status" ]]; then
	printf 'Error: patchChangelog did not update CHANGELOG.md.\n' >&2
	exit 1
fi

git add -- CHANGELOG.md
git commit -m "release: $version"
git tag --annotate --message "Release $tag" "$tag"

# Push the release commit and the tag together. The tag then points to a commit on origin.
git push --atomic origin HEAD "refs/tags/$tag"

if ! ./gradlew publishPlugin; then
	printf "Error: publishPlugin failed. Commit and tag '%s' are already on origin.\n" "$tag" >&2
	printf "Fix the cause and run './gradlew publishPlugin' again. Do not run this script again.\n" >&2
	exit 1
fi

printf "Published and tagged release '%s'.\n" "$tag"
