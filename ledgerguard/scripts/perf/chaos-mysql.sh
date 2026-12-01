#!/usr/bin/env bash
set -euo pipefail
REDIS_CONTAINER="${1:-ledgerguard-redis}"
echo "[F1] Sleeping 60s before stopping Redis (${REDIS_CONTAINER})..."
sleep 60
docker stop "${REDIS_CONTAINER}"
echo "[F1] Redis stopped for 20s..."
sleep 20
docker start "${REDIS_CONTAINER}"
echo "[F1] Redis restarted."