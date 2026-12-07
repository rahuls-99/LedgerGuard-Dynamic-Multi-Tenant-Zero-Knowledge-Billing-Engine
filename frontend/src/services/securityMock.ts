
import type {
    SecurityKey,
    SecurityKeyListResponse,
    SecurityPolicy,
    RegisterKeyRequest,
    RegisterKeyResponse,
    RevokeKeyRequest,
} from '../types/security';

const mockPolicy: SecurityPolicy = {
    signatureMode: 'OFF',
    signaturesRequired: false,
    algorithm: 'RS256',
    clockToleranceSeconds: 300,
    minimumRsaBits: 2048,
    maximumRsaBits: 4096,
    recommendedRsaBits: 3072,
    maximumActiveKeys: 5,
    maximumLifetimeDays: 730,
    serverTimeUtc: '2026-12-06T08:30:00Z',
    protectedEndpoints: [
        'POST /api/v1/ledger/post',
        'POST /api/v1/invoices',
    ],
};

let mockKeys: SecurityKey[] = [
    {
        keyId: 'key_demo_001',
        label: 'Production signing key',
        fingerprint: '3b1f9ac2e8d74156a0b2c4d6e8f0123456789abcdef0123456789abcdef01234',
        keySize: 3072,
        status: 'ACTIVE',
        createdAt: '2026-11-20T10:00:00Z',
        expiresAt: '2027-11-20T10:00:00Z',
        lastUsedAt: null,
    },
    {
        keyId: 'key_demo_002',
        label: 'Backup signing key',
        fingerprint: '7c2e4a6b8d0f123456789abcdef0123456789abcdef0123456789abcdef0123',
        keySize: 2048,
        status: 'EXPIRED',
        createdAt: '2025-10-10T09:00:00Z',
        expiresAt: '2026-10-10T09:00:00Z',
        lastUsedAt: '2026-09-15T12:30:00Z',
    },
];

let nextKeyNumber = 3;

const wait = (milliseconds = 250) =>
    new Promise<void>((resolve) => setTimeout(resolve, milliseconds));

export async function getMockPolicy(): Promise<SecurityPolicy> {
    await wait();
    return { ...mockPolicy, protectedEndpoints: [...mockPolicy.protectedEndpoints] };
}

export async function getMockKeys(): Promise<SecurityKeyListResponse> {
    await wait();

    const activeKeyCount = mockKeys.filter(
        (key) => key.status === 'ACTIVE'
    ).length;

    return {
        keys: mockKeys.map((key) => ({ ...key })),
        activeKeyCount,
        maximumActiveKeys: mockPolicy.maximumActiveKeys,
        limitReached: activeKeyCount >= mockPolicy.maximumActiveKeys,
    };
}

export async function registerMockKey(
    request: RegisterKeyRequest
): Promise<RegisterKeyResponse> {
    await wait();

    const normalizedLabel = request.label.trim();

    if (!normalizedLabel || normalizedLabel.length > 64) {
        throw { code: 'VALIDATION_ERROR', traceId: 'mock-register-validation' };
    }

    if (!request.publicKeyPem.includes('BEGIN PUBLIC KEY')) {
        throw { code: 'INVALID_PUBLIC_KEY', traceId: 'mock-register-invalid-key' };
    }

    if (mockKeys.some((key) => key.fingerprint === request.publicKeyPem)) {
        throw { code: 'KEY_ALREADY_REGISTERED', traceId: 'mock-register-duplicate' };
    }

    const activeKeyCount = mockKeys.filter(
        (key) => key.status === 'ACTIVE'
    ).length;

    if (activeKeyCount >= mockPolicy.maximumActiveKeys) {
        throw { code: 'KEY_LIMIT_REACHED', traceId: 'mock-register-limit' };
    }

    const keyId = `key_demo_${String(nextKeyNumber++).padStart(3, '0')}`;

    const fingerprint = `mock${keyId.replace(/\D/g, '').padStart(60, '0')}`;

    mockKeys = [
        {
            keyId,
            label: normalizedLabel,
            fingerprint,
            keySize: 3072,
            status: 'ACTIVE',
            createdAt: '2026-12-06T08:30:00Z',
            expiresAt: '2027-12-06T08:30:00Z',
            lastUsedAt: null,
        },
        ...mockKeys,
    ];

    return { keyId, fingerprint };
}

export async function revokeMockKey(
    keyId: string,
    _request: RevokeKeyRequest
): Promise<void> {
    await wait();

    const key = mockKeys.find((item) => item.keyId === keyId);

    if (!key || key.status !== 'ACTIVE') {
        throw { code: 'KEY_NOT_ALLOWED', traceId: 'mock-revoke-not-allowed' };
    }

    mockKeys = mockKeys.map((item) =>
        item.keyId === keyId
            ? { ...item, status: 'REVOKED' }
            : item
    );
}

export function resetMockSecurityData(): void {
    mockKeys = [
        {
            keyId: 'key_demo_001',
            label: 'Production signing key',
            fingerprint: '3b1f9ac2e8d74156a0b2c4d6e8f0123456789abcdef0123456789abcdef01234',
            keySize: 3072,
            status: 'ACTIVE',
            createdAt: '2026-11-20T10:00:00Z',
            expiresAt: '2027-11-20T10:00:00Z',
            lastUsedAt: null,
        },
        {
            keyId: 'key_demo_002',
            label: 'Backup signing key',
            fingerprint: '7c2e4a6b8d0f123456789abcdef0123456789abcdef0123456789abcdef0123',
            keySize: 2048,
            status: 'EXPIRED',
            createdAt: '2025-10-10T09:00:00Z',
            expiresAt: '2026-10-10T09:00:00Z',
            lastUsedAt: '2026-09-15T12:30:00Z',
        },
    ];
    nextKeyNumber = 3;
}
