
import type { SecurityKeyStatus } from '../../types/security';

interface KeyStatusChipProps {
    status: SecurityKeyStatus;
}

const STATUS_DETAILS: Record<
    SecurityKeyStatus,
    { label: string; icon: string }
> = {
    ACTIVE: { label: 'Active', icon: '✓' },
    EXPIRED: { label: 'Expired', icon: '◷' },
    REVOKED: { label: 'Revoked', icon: '🔒' },
};

export default function KeyStatusChip({ status }: KeyStatusChipProps) {
    const details = STATUS_DETAILS[status];

    return (
        <span className={`security-key-status security-key-status--${status.toLowerCase()}`}>
            <span aria-hidden="true">{details.icon}</span>
            <span>{details.label}</span>
        </span>
    );
}
