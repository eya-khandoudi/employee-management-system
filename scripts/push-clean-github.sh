#!/usr/bin/env bash
# Run from Git Bash (NOT Cursor agent terminal):
#   cd /d/employeemanager
#   bash scripts/push-clean-github.sh
set -euo pipefail
cd "$(dirname "$0")/.."

export GIT_AUTHOR_NAME="Eya Khandoudi"
export GIT_AUTHOR_EMAIL="khandoudiaya@gmail.com"
export GIT_COMMITTER_NAME="Eya Khandoudi"
export GIT_COMMITTER_EMAIL="khandoudiaya@gmail.com"

git checkout --orphan clean-main
git add -A
git reset HEAD -- target node_modules uploads HELP.md 2>/dev/null || true

TREE=$(git write-tree)
COMMIT=$(git commit-tree "$TREE" -m "Employee Management System: Spring Boot API and Angular frontend with JWT auth and PostgreSQL.")
git reset --hard "$COMMIT"
git branch -M main

echo "Commit (no co-author):"
git log -1 --format='%h %an <%ae>%n%s%n%b'

git remote remove origin 2>/dev/null || true
echo ""
echo "Now delete the old repo on GitHub (Settings -> Delete repository), then run:"
echo "  gh repo create eya-khandoudi/employee-management-system --public --source=. --remote=origin --push"
