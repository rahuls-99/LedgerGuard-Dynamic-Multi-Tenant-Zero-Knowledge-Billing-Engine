
import api from './api';
import {
    getMockPolicy,
    getMockKeys,
    registerMockKey,
    revokeMockKey,
} from './securityMock';

import type {
    SecurityPolicy,
    SecurityKeyListResponse,
    RegisterKeyRequest,
    RegisterKeyResponse,
    RevokeKeyRequest,
} from '../types/security';

const useMockSecurity =
    import.meta.env.VITE_MOCK_SECURITY !== 'false';

export async function fetchSecurityPolicy(): Promise<SecurityPolicy> {
    if (useMockSecurity) {
        return getMockPolicy();
    }

    const response = await api.get<SecurityPolicy>('/security/policy');
    return response.data;
}

export async function fetchSecurityKeys(): Promise<SecurityKeyListResponse> {
    if (useMockSecurity) {
        return getMockKeys();
    }

    const response = await api.get<SecurityKeyListResponse>('/security/keys');
    return response.data;
}

export async function registerSecurityKey(
    request: RegisterKeyRequest
): Promise<RegisterKeyResponse> {
    if (useMockSecurity) {
        return registerMockKey(request);
    }

    const response = await api.post<RegisterKeyResponse>(
        '/security/keys',
        request
    );

    return response.data;
}

export async function revokeSecurityKey(
    keyId: string,
    request: RevokeKeyRequest
): Promise<void> {
    if (useMockSecurity) {
        return revokeMockKey(keyId, request);
    }

    await api.delete(`/security/keys/${encodeURIComponent(keyId)}`, {
        data: request,
    });
}
