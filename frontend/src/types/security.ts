
export type SignatureMode = 'OFF' | 'REPORT_ONLY' | 'ENFORCED';

export type SecurityKeyStatus = 'ACTIVE' | 'EXPIRED' | 'REVOKED';

export type RevokeReason = 'LOST' | 'COMPROMISED' | 'ROTATED' | 'OTHER';

export interface SecurityPolicy {
    signatureMode: SignatureMode;
    signaturesRequired: boolean;
    algorithm: string;
    clockToleranceSeconds: number;
    minimumRsaBits: number;
    maximumRsaBits: number;
    recommendedRsaBits: number;
    maximumActiveKeys: number;
    maximumLifetimeDays: number;
    serverTimeUtc: string;
    protectedEndpoints: string[];
}

export interface SecurityKey {
    keyId: string;
    label: string;
    fingerprint: string;
    keySize: number;
    status: SecurityKeyStatus;
    createdAt: string;
    expiresAt: string;
    lastUsedAt: string | null;
}

export interface SecurityKeyListResponse {
    keys: SecurityKey[];
    activeKeyCount: number;
    maximumActiveKeys: number;
    limitReached: boolean;
}

export interface RegisterKeyRequest {
    label: string;
    publicKeyPem: string;
    lifetimeDays: number;
}

export interface RegisterKeyResponse {
    keyId: string;
    fingerprint: string;
}

export interface RevokeKeyRequest {
    reason: RevokeReason;
    note?: string;
}

export interface SecurityApiError {
    code: string;
    traceId?: string;
}

export interface SecurityPageData {
    policy: SecurityPolicy;
    keyList: SecurityKeyListResponse | null;
    isAdmin: boolean;
}
