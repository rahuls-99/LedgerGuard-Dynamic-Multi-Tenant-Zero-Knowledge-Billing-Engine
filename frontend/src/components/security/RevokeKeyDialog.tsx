
import { useRef, useState } from 'react';
import type { ReactNode } from 'react';
import type { SecurityKey, RevokeReason } from '../../types/security';
import { ConfirmModal } from '../ConfirmModal/ConfirmModal';

interface RevokeKeyDialogProps {
    open: boolean;
    keyItem: SecurityKey | null;
    loading?: boolean;
    onCancel: () => void;
    onRevoke: (
        keyId: string,
        request: { reason: RevokeReason; note?: string }
    ) => Promise<void>;
}

const REASONS: { value: RevokeReason; label: string }[] = [
    { value: 'LOST', label: 'Lost' },
    { value: 'COMPROMISED', label: 'Compromised' },
    { value: 'ROTATED', label: 'Rotated' },
    { value: 'OTHER', label: 'Other' },
];

export default function RevokeKeyDialog({
    open,
    keyItem,
    loading = false,
    onCancel,
    onRevoke,
}: RevokeKeyDialogProps) {
    const [reason, setReason] = useState<RevokeReason | ''>('');
    const [note, setNote] = useState('');
    const [confirmation, setConfirmation] = useState('');
    const [error, setError] = useState('');
    const requestInProgress = useRef(false);

    if (!open || !keyItem) return null;

    const exactMatch = confirmation === keyItem.label;
    const canRevoke =
        Boolean(reason) &&
        exactMatch &&
        !loading &&
        keyItem.status === 'ACTIVE';

    const handleCancel = () => {
        if (requestInProgress.current) return;

        setReason('');
        setNote('');
        setConfirmation('');
        setError('');
        onCancel();
    };

    const handleRevoke = async () => {
        if (!canRevoke || !reason || requestInProgress.current) return;

        requestInProgress.current = true;
        setError('');

        try {
            await onRevoke(keyItem.keyId, {
                reason,
                ...(note.trim() ? { note: note.trim() } : {}),
            });

            setReason('');
            setNote('');
            setConfirmation('');
            setError('');
        } catch {
            setError('Unable to revoke this key. Please try again.');
        } finally {
            requestInProgress.current = false;
        }
    };

    const summary: ReactNode = (
        <div className="security-revoke-dialog__details">
            <p><strong>Key label:</strong> {keyItem.label}</p>
            <p><strong>Key ID:</strong> {keyItem.keyId}</p>
            <p><strong>Fingerprint:</strong> {keyItem.fingerprint}</p>

            <p>
                Revocation is irreversible. Clients using this key will
                have their requests rejected within approximately 30 seconds.
            </p>

            <label htmlFor="security-revoke-reason">
                Reason (required)
            </label>
            <select
                id="security-revoke-reason"
                value={reason}
                onChange={(event) =>
                    setReason(event.target.value as RevokeReason | '')
                }
            >
                <option value="">Select a reason</option>
                {REASONS.map((item) => (
                    <option key={item.value} value={item.value}>
                        {item.label}
                    </option>
                ))}
            </select>

            <label htmlFor="security-revoke-note">
                Additional note (optional)
            </label>
            <textarea
                id="security-revoke-note"
                value={note}
                onChange={(event) => setNote(event.target.value)}
                maxLength={200}
                rows={3}
            />
            <p>{note.length}/200 characters</p>

            <label htmlFor="security-revoke-confirmation">
                Type <strong>{keyItem.label}</strong> to confirm
            </label>
            <input
                id="security-revoke-confirmation"
                value={confirmation}
                onChange={(event) => setConfirmation(event.target.value)}
                autoComplete="off"
            />

            {error && <p role="alert">{error}</p>}
        </div>
    );

    return (
        <ConfirmModal
            open={open}
            title="Revoke API key?"
            summary={summary}
            warning="This action cannot be undone. Clients using this key will be rejected within approximately 30 seconds."
            variant="danger"
            confirmLabel="Revoke key"
            cancelLabel="Cancel"
            onCancel={handleCancel}
            onConfirm={() => void handleRevoke()}
            loading={loading}
            confirmDisabled={!canRevoke}
        />
    );
}
