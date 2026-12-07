
import type { SecurityKey } from '../../types/security';
import KeyStatusChip from './KeyStatusChip';
import CopyableValue from './CopyableValue';
import FingerprintValue from './FingerprintValue';

interface KeyRowProps {
    securityKey: SecurityKey;
    onRevoke: (key: SecurityKey) => void;
}

function formatUtcDate(value: string | null): string {
    if (!value) return '—';

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) return '—';

    return `${new Intl.DateTimeFormat('en-GB', {
        dateStyle: 'medium',
        timeStyle: 'short',
        timeZone: 'UTC',
    }).format(date)} UTC`;
}

export default function KeyRow({ securityKey, onRevoke }: KeyRowProps) {
    return (
        <tr>
            <td>
                <strong>{securityKey.label}</strong>
            </td>

            <td>
                <CopyableValue
                    value={securityKey.keyId}
                    label="key ID"
                />
            </td>

            <td>
                <FingerprintValue fingerprint={securityKey.fingerprint} />
            </td>

            <td>{securityKey.keySize} bits</td>

            <td>
                <KeyStatusChip status={securityKey.status} />
            </td>

            <td>{formatUtcDate(securityKey.createdAt)}</td>

            <td>{formatUtcDate(securityKey.expiresAt)}</td>

            <td>
                {securityKey.lastUsedAt ? (
                    formatUtcDate(securityKey.lastUsedAt)
                ) : (
                    <span title="Tracking starts when signature verification is enabled.">
                        —
                    </span>
                )}
            </td>

            <td>
                {securityKey.status === 'ACTIVE' && (
                    <button
                        type="button"
                        className="security-key-row__revoke"
                        onClick={() => onRevoke(securityKey)}
                        aria-label={`Revoke ${securityKey.label}`}
                    >
                        Revoke
                    </button>
                )}
            </td>
        </tr>
    );
}
