#!/usr/bin/env bash
set -euo pipefail
TOXIPROXY_API="${TOXIPROXY_API:-http://127.0.0.1:8474}"
PROXY_NAME="${PROXY_NAME:-mysql_proxy}"
echo "[F4] Sleeping 60s before adding +2000ms latency via Toxiproxy..."
sleep 60
curl -sf -X POST "${TOXIPROXY_API}/proxies/${PROXY_NAME}/toxics" \
  -d '{"name":"latency_2s","type":"latency","stream":"downstream","attributes":{"latency":2000,"jitter":0}}' >/dev/null
sleep 15
curl -sf -X DELETE "${TOXIPROXY_API}/proxies/${PROXY_NAME}/toxics/latency_2s" >/dev/null || true
echo "[F4] Removed latency toxic."