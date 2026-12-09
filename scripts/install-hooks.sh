#!/bin/sh
# Cài git hooks sau khi clone.
#   sh scripts/install-hooks.sh            # chỉ cài hooks

set -e

ROOT=$(git rev-parse --show-toplevel)
cd "$ROOT"

git config core.hooksPath .githooks
chmod +x .githooks/*
echo "Đã cài git hooks từ .githooks:"
ls -1 .githooks | sed 's/^/  - /'