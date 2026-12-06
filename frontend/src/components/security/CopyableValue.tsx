
import { useState } from 'react';

interface CopyableValueProps {
    value: string;
    label: string;
    displayValue?: string;
}

export default function CopyableValue({
    value,
    label,
    displayValue,
}: CopyableValueProps) {
    const [copied, setCopied] = useState(false);

    const handleCopy = async () => {
        try {
            if (navigator.clipboard?.writeText) {
                await navigator.clipboard.writeText(value);
            } else {
                const textarea = document.createElement('textarea');
                textarea.value = value;
                textarea.style.position = 'fixed';
                textarea.style.opacity = '0';
                document.body.appendChild(textarea);
                textarea.select();

                const successful = document.execCommand('copy');
                textarea.remove();

                if (!successful) {
                    throw new Error('Copy failed');
                }
            }

            setCopied(true);
            window.setTimeout(() => setCopied(false), 2000);
        } catch {
            setCopied(false);
        }
    };

    return (
        <span className="security-copyable-value">
            <code>{displayValue ?? value}</code>
            <button
                type="button"
                onClick={() => void handleCopy()}
                aria-label={`Copy ${label}`}
                title={`Copy ${label}`}
            >
                Copy
            </button>
            <span className="security-copyable-value__announcement" role="status" aria-live="polite">
                {copied ? 'Copied' : ''}
            </span>
        </span>
    );
}
