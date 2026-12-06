
export interface PublicKeyCheckResult {
    valid: boolean;
    message: string;
}

const PRIVATE_KEY_WARNING =
    'This looks like a private key or certificate. Do not paste it here. If this key was ever shared, treat it as compromised, delete it and generate a new key pair.';

const PUBLIC_KEY_BEGIN = '-----BEGIN PUBLIC KEY-----';
const PUBLIC_KEY_END = '-----END PUBLIC KEY-----';

export function publicKeyCheck(text: string): PublicKeyCheckResult {
    try {
        // Detect sensitive material before any other validation.
        if (/-----BEGIN [^-]*PRIVATE KEY-----/i.test(text)) {
            return { valid: false, message: PRIVATE_KEY_WARNING };
        }

        if (/-----BEGIN CERTIFICATE-----/i.test(text)) {
            return { valid: false, message: PRIVATE_KEY_WARNING };
        }

        if (!text.trim()) {
            return {
                valid: false,
                message: 'Paste a public key in PEM format.',
            };
        }

        // Maximum size: 4 KB.
        if (new TextEncoder().encode(text).length > 4096) {
            return {
                valid: false,
                message: 'The public key must not exceed 4 KB.',
            };
        }

        const normalized = text.replace(/\r\n/g, '\n');
        const lines = normalized.split('\n');

        const beginCount = lines.filter(
            (line) => line.trim() === PUBLIC_KEY_BEGIN
        ).length;

        const endCount = lines.filter(
            (line) => line.trim() === PUBLIC_KEY_END
        ).length;

        if (beginCount !== 1 || endCount !== 1) {
            return {
                valid: false,
                message: 'Provide exactly one BEGIN PUBLIC KEY and END PUBLIC KEY block.',
            };
        }

        const beginIndex = lines.findIndex(
            (line) => line.trim() === PUBLIC_KEY_BEGIN
        );

        const endIndex = lines.findIndex(
            (line) => line.trim() === PUBLIC_KEY_END
        );

        if (beginIndex < 0 || endIndex <= beginIndex) {
            return {
                valid: false,
                message: 'The public key PEM block is incomplete or incorrectly ordered.',
            };
        }

        const outsideContent = [
            ...lines.slice(0, beginIndex),
            ...lines.slice(endIndex + 1),
        ];

        if (outsideContent.some((line) => line.trim() !== '')) {
            return {
                valid: false,
                message: 'Remove all text outside the public key PEM block.',
            };
        }

        const body = lines.slice(beginIndex + 1, endIndex);

        if (
            body.length === 0 ||
            body.some((line) => !/^[A-Za-z0-9+/]+=*$/.test(line.trim())) ||
            body.some((line) => line.trim().length === 0)
        ) {
            return {
                valid: false,
                message: 'The public key PEM body contains invalid characters or is empty.',
            };
        }

        return {
            valid: true,
            message: 'Public key PEM format looks valid.',
        };
    } catch {
        return {
            valid: false,
            message: 'Unable to validate the public key. Please check the input.',
        };
    }
}

