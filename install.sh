#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

echo "=== Vertex — Install ==="

# Ensure the data directory exists for H2
mkdir -p data

# Download + compile dependencies (the big compile happens here, not at boot)
echo "--- Resolving dependencies and compiling ---"
sbt -batch -Dsbt.log.noformat=true update compile

echo ""
echo "=== Install complete ==="
echo "Run the app with: sbt run"
echo "Then open: http://localhost:9000"
echo "Demo login: cenius@cenius.ai / cenius"
