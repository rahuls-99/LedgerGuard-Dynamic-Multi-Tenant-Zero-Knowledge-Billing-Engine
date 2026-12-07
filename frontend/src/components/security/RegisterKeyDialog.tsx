
import { useCallback, useEffect, useRef, useState } from 'react';
import type { RegisterKeyRequest, RegisterKeyResponse } from '../../types/security';
import { publicKeyCheck } from './publicKeyCheck';
import PublicKeyInput from './PublicKeyInput';
import CopyableValue from './CopyableValue';

interface RegisterKeyDialogProps {
    open: boolean;
    onClose: () => void;
    onRegister: (request: RegisterKeyRequest) => Promise<RegisterKeyResponse>;
}

const SAFE_ERRORS: Record<string, string> = {
    PRIVATE_KEY_REJECTED: 'Private keys are not accepted. Submit a public key only.',
    INVALID_PUBLIC_KEY: 'The public key is invalid. Check the PEM format.',
    KEY_ALREADY_REGISTERED: 'This public key is already registered.',
    KEY_LIMIT_REACHED: 'The maximum number of active keys has been reached.',
    KEY_NOT_ALLOWED: 'You are not allowed to register this key.',
    VALIDATION_ERROR: 'Please check the information and try again.',
};

export default function RegisterKeyDialog({
    open,
    onClose,
    onRegister,
}: RegisterKeyDialogProps) {
    const [label, setLabel] = useState('');
    const [publicKeyPem, setPublicKeyPem] = useState('');
    const [lifetimeDays, setLifetimeDays] = useState(365);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState('');
    const [traceId, setTraceId] = useState('');
    const [registered, setRegistered] = useState<RegisterKeyResponse | null>(null);

    const dialogRef = useRef<HTMLDivElement>(null);
    const labelRef = useRef<HTMLInputElement>(null);
    const requestInProgress = useRef(false);

    const labelValid = /^[A-Za-z0-9 ._-]{1,64}$/.test(label.trim());
    const keyResult = publicKeyCheck(publicKeyPem);

    const canSubmit =
        labelValid && keyResult.valid && !submitting && !registered;

    const clearForm = useCallback(() => {
        setLabel('');
        setPublicKeyPem('');
        setLifetimeDays(365);
        setError('');
        setTraceId('');
        setRegistered(null);
    }, []);

    const handleClose = useCallback(() => {
        if (requestInProgress.current) return;
        clearForm();
        onClose();
    }, [clearForm, onClose]);

    useEffect(() => {
        if (open) {
            labelRef.current?.focus();
        }
    }, [open]);

    useEffect(() => {
        if (!open) return;

        const handleKeyDown = (event: KeyboardEvent) => {
            if (event.key === 'Escape' && !requestInProgress.current) {
                handleClose();
            }

            if (event.key === 'Tab' && dialogRef.current) {
                const focusable = dialogRef.current.querySelectorAll<HTMLElement>(
                    'button:not(:disabled), input:not(:disabled), textarea:not(:disabled), select:not(:disabled)'
                );

                if (!focusable.length) return;

                const first = focusable[0];
                const last = focusable[focusable.length - 1];

                if (event.shiftKey && document.activeElement === first) {
                    event.preventDefault();
                    last.focus();
                } else if (!event.shiftKey && document.activeElement === last) {
                    event.preventDefault();
                    first.focus();
                }
            }
        };

        document.addEventListener('keydown', handleKeyDown);

        return () => document.removeEventListener('keydown', handleKeyDown);
    }, [open, handleClose]);

   

    if (!open) return null;

    const handleSubmit = async (event: React.FormEvent<HTMLFormElement>) => {
        event.preventDefault();

        if (!canSubmit || requestInProgress.current) return;

        requestInProgress.current = true;
        setSubmitting(true);
        setError('');
        setTraceId('');

        try {
            const result = await onRegister({
                label: label.trim(),
                publicKeyPem,
                lifetimeDays,
            });

            setRegistered(result);
            setPublicKeyPem('');
        } catch (cause) {
            const failure = cause as {
                code?: string;
                traceId?: string;
            };

            setError(
                SAFE_ERRORS[failure.code ?? ''] ??
                'Unable to register the key. Check your connection and try again.'
            );
            setTraceId(failure.traceId ?? '');
        } finally {
            requestInProgress.current = false;
            setSubmitting(false);
        }
    };

    return (
        <div className="security-dialog-backdrop">
            <div
                ref={dialogRef}
                className="security-dialog"
                role="dialog"
                aria-modal="true"
                aria-labelledby="register-key-title"
            >
                <h2 id="register-key-title">Register API public key</h2>

                {registered ? (
                    <div>
                        <p role="status">Public key registered successfully.</p>

                        <p>Key ID</p>
                        <CopyableValue
                            value={registered.keyId}
                            label="registered key ID"
                        />

                        <p>Fingerprint</p>
                        <CopyableValue
                            value={registered.fingerprint}
                            label="registered key fingerprint"
                        />

                        <p>
                            Compare this fingerprint with the value shown by your key generator.
                        </p>

                        <button type="button" onClick={handleClose}>
                            Close
                        </button>
                    </div>
                ) : (
                    <form onSubmit={(event) => void handleSubmit(event)}>
                        <label htmlFor="security-key-label">
                            Key label
                        </label>

                        <input
                            ref={labelRef}
                            id="security-key-label"
                            value={label}
                            onChange={(event) => setLabel(event.target.value)}
                            maxLength={64}
                            autoComplete="off"
                            aria-describedby="security-key-label-help"
                        />

                        <p id="security-key-label-help">
                            {label.length}/64 characters. Use letters, numbers, spaces, dots,
                            hyphens or underscores.
                        </p>

                        <PublicKeyInput
                            value={publicKeyPem}
                            onChange={setPublicKeyPem}
                        />

                        <label htmlFor="security-key-lifetime">
                            Key lifetime
                        </label>

                        <select
                            id="security-key-lifetime"
                            value={lifetimeDays}
                            onChange={(event) =>
                                setLifetimeDays(Number(event.target.value))
                            }
                        >
                            <option value={90}>90 days</option>
                            <option value={365}>365 days (recommended)</option>
                            <option value={730}>730 days</option>
                        </select>

                        {error && (
                            <div role="alert">
                                <p>{error}</p>
                                {traceId && (
    <p>
        Trace ID:{" "}
        <CopyableValue value={traceId} label="trace ID" />
    </p>
)}
                            </div>
                        )}

                        <div className="security-dialog__actions">
                            <button
                                type="button"
                                onClick={handleClose}
                                disabled={submitting}
                            >
                                Cancel
                            </button>

                            <button
                                type="submit"
                                disabled={!canSubmit}
                            >
                                {submitting ? 'Registering...' : 'Register key'}
                            </button>
                        </div>
                    </form>
                )}
            </div>
        </div>
    );
}
