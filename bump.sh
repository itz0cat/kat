#!/usr/bin/env bash
set -euo pipefail

NO_BUILD=false
ARG=""

for arg in "$@"; do
  case "$arg" in
    --no-build)
      NO_BUILD=true
      ;;
    *)
      ARG="$arg"
      ;;
  esac
done

if [ ! -f "gradle.properties" ]; then
  echo "Error: must run from the repository root (gradle.properties not found)." >&2
  exit 1
fi

if [ -n "$(git status --porcelain)" ]; then
  echo "Error: working tree is not clean. Commit or stash changes first." >&2
  exit 1
fi

BRANCH="$(git rev-parse --abbrev-ref HEAD)"
if [ "$BRANCH" != "main" ]; then
  echo "Error: must be on main branch (currently on $BRANCH)." >&2
  exit 1
fi

CURRENT="$(grep -E '^mod_version=' gradle.properties | cut -d'=' -f2 | tr -d '[:space:]')"
if [ -z "$CURRENT" ]; then
  echo "Error: could not read mod_version from gradle.properties." >&2
  exit 1
fi

IFS='.' read -r MAJOR MINOR PATCH <<< "$CURRENT"

BUMP_TYPE="${ARG:-patch}"
case "$BUMP_TYPE" in
  patch)
    NEW="$MAJOR.$MINOR.$((PATCH + 1))"
    ;;
  minor)
    NEW="$MAJOR.$((MINOR + 1)).0"
    ;;
  major)
    NEW="$((MAJOR + 1)).0.0"
    ;;
  *)
    if [[ "$BUMP_TYPE" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
      NEW="$BUMP_TYPE"
    else
      echo "Usage: $0 [--no-build] [patch|minor|major|X.Y.Z]" >&2
      exit 1
    fi
    ;;
esac

TMP_FILE="$(mktemp)"
sed "s/^mod_version=.*/mod_version=$NEW/" gradle.properties > "$TMP_FILE"
mv "$TMP_FILE" gradle.properties

if [ "$NO_BUILD" = false ]; then
  ./gradlew build --no-daemon
fi

git add gradle.properties
git commit -m "bump: v$NEW"
git tag -a "v$NEW" -m "Kat v$NEW"
git push origin main
git push origin "v$NEW"

OWNER="$(gh api user --jq .login 2>/dev/null || git remote get-url origin | sed -E 's#.*[:/]([^/]+)/[^/]+(\.git)?$#\1#')"
echo "Release URL: https://github.com/$OWNER/kat/releases/tag/v$NEW"
echo "Expected jar: kat-$NEW-mc1.21.11.jar"
