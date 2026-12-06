
export default function SigningHelpCard() {
    return (
        <section
            className="signing-help-card"
            aria-labelledby="signing-help-title"
        >
            <h2 id="signing-help-title">Signing integration help</h2>

            <p>
                Signed requests use the following headers:
            </p>

            <ul>
                <li><code>X-Key-Id</code> — registered public key identifier</li>
                <li><code>X-Timestamp</code> — request timestamp in UTC</li>
                <li><code>X-Nonce</code> — unique value for each request</li>
                <li><code>X-Signature</code> — signature generated with your private key</li>
            </ul>

            <h3>Canonical request format</h3>
            <pre>
{`METHOD
PATH
TIMESTAMP
NONCE
IDEMPOTENCY_KEY
SHA256_HEX_OF_BODY`}
            </pre>

            <p>
                Sign the exact UTF-8 bytes of this canonical string.
                Do not change line endings, spaces or request-body bytes.
            </p>

            <h3>Retry guidance</h3>
            <p>
                Use the same Idempotency-Key when retrying the same operation.
                Generate a fresh timestamp and nonce for each request attempt.
            </p>

            <h3>Node.js example</h3>
            <pre>
{`import { sign } from "node:crypto";

const signature = sign(
  "RSA-SHA256",
  Buffer.from(canonicalRequest, "utf8"),
  privateKey
).toString("base64");`}
            </pre>

            <p>
                Keep your private key in a secure local environment.
                Never paste it into this page, a chat, or an AI tool.
            </p>

            <p>
                See <a href="/docs/SIGNING_CLIENT.md">Signing Client Documentation</a>
                for further instructions.
            </p>
        </section>
    );
}
