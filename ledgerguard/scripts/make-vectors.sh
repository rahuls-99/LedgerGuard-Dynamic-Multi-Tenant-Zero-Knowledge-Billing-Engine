#!/usr/bin/env bash
set -euo pipefail

OUT_DIR="docs/contracts/security"
KEY_DIR="$OUT_DIR/test-keys"
mkdir -p "$KEY_DIR"

PRIV="$KEY_DIR/TEST-ONLY-private.pem"
PUB="$KEY_DIR/public.pem"
VECTORS="$OUT_DIR/signing-vectors.json"

if [ ! -f "$PRIV" ]; then
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -pkeyopt rsa_keygen_pubexp:65537 -out "$PRIV"
  chmod 600 "$PRIV"
fi
openssl rsa -in "$PRIV" -pubout -out "$PUB"

b64url() {
  openssl base64 -A | tr '+/' '-_' | tr -d '='
}

sha256_hex() {
  openssl dgst -sha256 -r | awk '{print $1}'
}

sign_pkcs1() {
  printf '%s' "$1" | openssl dgst -sha256 -sign "$PRIV" | b64url
}

sign_pss() {
  printf '%s' "$1" | openssl dgst -sha256 -sigopt rsa_padding_mode:pss -sigopt rsa_pss_saltlen:32 -sign "$PRIV" | b64url
}

FINGERPRINT=$(openssl rsa -pubin -in "$PUB" -outform DER | sha256_hex)

BODY_JSON='{"walletId":"w-1","amount":100}'
H_JSON=$(printf '%s' "$BODY_JSON" | sha256_hex)
CAN_JSON=$(printf 'LG-SIG-V1\nPOST\n/api/v1/ledger/post\n\n1732896000\nnonce-1\nkey_01TEST\napplication/json\nidem-1\n%s' "$H_JSON")
SIG_JSON=$(sign_pkcs1 "$CAN_JSON")

H_EMPTY=$(printf '' | sha256_hex)
CAN_EMPTY=$(printf 'LG-SIG-V1\nGET\n/api/v1/wallets\n\n1732896000\nnonce-2\nkey_01TEST\n\n\n%s' "$H_EMPTY")
SIG_EMPTY=$(sign_pkcs1 "$CAN_EMPTY")

BODY_UTF8='{"note":"₹500 नमस्ते"}'
H_UTF8=$(printf '%s' "$BODY_UTF8" | sha256_hex)
CAN_UTF8=$(printf 'LG-SIG-V1\nPOST\n/api/v1/ledger/post\nlimit=10&sort=asc\n1732896000\nnonce-3\nkey_01TEST\napplication/json; charset=utf-8\nidem-3\n%s' "$H_UTF8")
SIG_UTF8=$(sign_pkcs1 "$CAN_UTF8")

SIG_PSS=$(sign_pss "$CAN_JSON")

cat > "$VECTORS" <<EOF
{
  "keyId": "key_01TEST",
  "publicKeyFingerprint": "$FINGERPRINT",
  "vectors": [
    {
      "name": "json_post_valid",
      "expectedValid": true,
      "method": "POST",
      "path": "/api/v1/ledger/post",
      "rawQuery": "",
      "timestamp": "1732896000",
      "nonce": "nonce-1",
      "keyId": "key_01TEST",
      "contentType": "application/json",
      "idempotencyKey": "idem-1",
      "body": "{\"walletId\":\"w-1\",\"amount\":100}",
      "expectedBodyHash": "$H_JSON",
      "signature": "$SIG_JSON"
    },
    {
      "name": "empty_body_get_valid",
      "expectedValid": true,
      "method": "GET",
      "path": "/api/v1/wallets",
      "rawQuery": "",
      "timestamp": "1732896000",
      "nonce": "nonce-2",
      "keyId": "key_01TEST",
      "contentType": "",
      "idempotencyKey": "",
      "body": "",
      "expectedBodyHash": "$H_EMPTY",
      "signature": "$SIG_EMPTY"
    },
    {
      "name": "utf8_hindi_rupee_and_query_valid",
      "expectedValid": true,
      "method": "POST",
      "path": "/api/v1/ledger/post",
      "rawQuery": "limit=10&sort=asc",
      "timestamp": "1732896000",
      "nonce": "nonce-3",
      "keyId": "key_01TEST",
      "contentType": "application/json; charset=utf-8",
      "idempotencyKey": "idem-3",
      "body": "{\"note\":\"₹500 नमस्ते\"}",
      "expectedBodyHash": "$H_UTF8",
      "signature": "$SIG_UTF8"
    },
    {
      "name": "pss_signature_rejected",
      "expectedValid": false,
      "method": "POST",
      "path": "/api/v1/ledger/post",
      "rawQuery": "",
      "timestamp": "1732896000",
      "nonce": "nonce-1",
      "keyId": "key_01TEST",
      "contentType": "application/json",
      "idempotencyKey": "idem-1",
      "body": "{\"walletId\":\"w-1\",\"amount\":100}",
      "expectedBodyHash": "$H_JSON",
      "signature": "$SIG_PSS"
    }
  ]
}
EOF