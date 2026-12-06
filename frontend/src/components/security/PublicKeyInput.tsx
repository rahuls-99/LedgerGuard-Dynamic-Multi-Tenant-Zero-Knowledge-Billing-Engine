
import { useState } from 'react';
import { publicKeyCheck } from './publicKeyCheck';

interface PublicKeyInputProps {
    value: string;
    onChange: (value: string) => void;
}

export default function PublicKeyInput({
    value,
    onChange,
}: PublicKeyInputProps) {
    const [touched, setTouched] = useState(false);
    const result = touched ? publicKeyCheck(value) : null;

    const isSensitive =
        result?.message.startsWith('This looks like a private key or certificate.');

    const clearInput = () => {
        onChange('');
        setTouched(false);
    };

    return (
        <div className="security-public-key-input">
            <label htmlFor="security-public-key">
                Public key (PEM format)
            </label>

            <textarea
                id="security-public-key"
                value={value}
                onChange={(event) => {
                    onChange(event.target.value);
                    setTouched(true);
                }}
                onBlur={() => setTouched(true)}
                rows={8}
                placeholder="-----BEGIN PUBLIC KEY-----"
                autoComplete="off"
                autoCapitalize="off"
                autoCorrect="off"
                spellCheck={false}
                className="security-public-key-input__textarea"
                aria-describedby="security-public-key-help security-public-key-result"
                aria-invalid={Boolean(result && !result.valid)}
            />

            <p id="security-public-key-help">
                Paste only your public key. Never paste a private key or certificate.
                Maximum size: 4 KB.
            </p>

            {value && (
                <button type="button" onClick={clearInput}>
                    Clear key
                </button>
            )}

            <p
                id="security-public-key-result"
                role={isSensitive ? 'alert' : 'status'}
                aria-live={isSensitive ? 'assertive' : 'polite'}
            >
                {result?.message ?? ''}
            </p>
        </div>
    );
}
