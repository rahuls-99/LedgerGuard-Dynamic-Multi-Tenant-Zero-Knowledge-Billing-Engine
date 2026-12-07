
import type { SecurityPolicy } from '../../types/security';

interface PolicyCardProps {
    policy: SecurityPolicy;
}

const MODE_LABELS = {
    OFF: 'Off',
    REPORT_ONLY: 'Report only',
    ENFORCED: 'Enforced',
};

const MODE_DESCRIPTIONS = {
    OFF: 'Signatures are not enforced yet.',
    REPORT_ONLY: 'Signature failures are logged but requests are allowed.',
    ENFORCED: 'Requests must have valid signatures.',
};

export default function PolicyCard({ policy }: PolicyCardProps) {
    return (
        <section className="security-policy-card" aria-labelledby="security-policy-title">
            <div className="security-policy-card__header">
                <div>
                    <h2 id="security-policy-title">Signing policy</h2>
                    <p>Organization request-signing configuration</p>
                </div>

                <span className={`security-policy-card__mode security-policy-card__mode--${policy.signatureMode.toLowerCase()}`}>
                    {MODE_LABELS[policy.signatureMode]}
                </span>
            </div>

            <p className="security-policy-card__description">
                {MODE_DESCRIPTIONS[policy.signatureMode]}
            </p>

            <div className="security-policy-card__requirement">
                <strong>
                    {policy.signaturesRequired
                        ? 'Signatures required by this organization'
                        : 'Signatures are not currently required'}
                </strong>
                <p>
                    {policy.signaturesRequired
                        ? 'Protected requests must include a valid signature.'
                        : 'The current organization policy does not require signed requests.'}
                </p>
            </div>

            <h3>Server security configuration</h3>

            <dl className="security-policy-card__facts">
                <div>
                    <dt>Algorithm</dt>
                    <dd>{policy.algorithm}</dd>
                </div>
                <div>
                    <dt>Clock tolerance</dt>
                    <dd>±{policy.clockToleranceSeconds} seconds</dd>
                </div>
                <div>
                    <dt>RSA key size</dt>
                    <dd>
                        {policy.minimumRsaBits}–{policy.maximumRsaBits} bits
                    </dd>
                </div>
                <div>
                    <dt>Recommended RSA size</dt>
                    <dd>{policy.recommendedRsaBits} bits</dd>
                </div>
                <div>
                    <dt>Maximum active keys</dt>
                    <dd>{policy.maximumActiveKeys}</dd>
                </div>
                <div>
                    <dt>Maximum key lifetime</dt>
                    <dd>{policy.maximumLifetimeDays} days</dd>
                </div>
                <div>
                    <dt>Server time</dt>
                    <dd>
                        {new Intl.DateTimeFormat('en-GB', {
                            dateStyle: 'medium',
                            timeStyle: 'medium',
                            timeZone: 'UTC',
                        }).format(new Date(policy.serverTimeUtc))} UTC
                    </dd>
                </div>
            </dl>

            <h3>Protected endpoints</h3>
            <ul className="security-policy-card__endpoints">
                {policy.protectedEndpoints.map((endpoint) => (
                    <li key={endpoint}>
                        <code>{endpoint}</code>
                    </li>
                ))}
            </ul>
        </section>
    );
}
