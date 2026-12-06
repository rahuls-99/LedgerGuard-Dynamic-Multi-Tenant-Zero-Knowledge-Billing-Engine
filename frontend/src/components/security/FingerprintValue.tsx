
import CopyableValue from './CopyableValue';

interface FingerprintValueProps {
    fingerprint: string;
}

export default function FingerprintValue({
    fingerprint,
}: FingerprintValueProps) {
    const normalized = fingerprint.toLowerCase();
    const grouped = normalized.match(/.{1,8}/g)?.join(' ') ?? normalized;
    const shortValue =
        normalized.length > 16
            ? `${normalized.slice(0, 8)}…${normalized.slice(-8)}`
            : normalized;

    return (
        <span
            className="security-fingerprint"
            title={grouped}
        >
            <span className="security-fingerprint__short">
                {shortValue}
            </span>

            <span className="security-fingerprint__copy">
                <CopyableValue
                    value={normalized}
                    label="full key fingerprint"
                    displayValue="Copy fingerprint"
                />
            </span>
        </span>
    );
}
