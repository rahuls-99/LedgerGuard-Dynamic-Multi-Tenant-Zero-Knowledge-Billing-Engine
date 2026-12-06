
import { useCallback, useEffect, useState } from 'react';
import {
    fetchSecurityPolicy,
    fetchSecurityKeys,
    registerSecurityKey,
    revokeSecurityKey,
} from '../services/securityService';

import type {
    SecurityPolicy,
    SecurityKeyListResponse,
    RegisterKeyRequest,
    RegisterKeyResponse,
    RevokeKeyRequest,
} from '../types/security';

interface SecurityError {
    code?: string;
    traceId?: string;
}

export interface SecurityErrorState {
    message: string;
    traceId?: string;
}

interface SecurityErrorResponse {
    status?: number;
    headers?: {
        get?: (name: string) => unknown;
        'x-trace-id'?: unknown;
        'X-Trace-Id'?: unknown;
    };
    data?: {
        code?: string;
        traceId?: string;
    };
}

const ERROR_MESSAGES: Record<string, string> = {
    PRIVATE_KEY_REJECTED: 'Private keys are not accepted. Submit a public key only.',
    INVALID_PUBLIC_KEY: 'The public key is invalid. Check the PEM format.',
    KEY_ALREADY_REGISTERED: 'This public key is already registered.',
    KEY_LIMIT_REACHED: 'The maximum number of active keys has been reached.',
    KEY_NOT_ALLOWED: 'This key cannot be changed.',
    VALIDATION_ERROR: 'Please check the information and try again.',
};

function mapSecurityError(error: unknown): SecurityErrorState {
    const details = (error ?? {}) as SecurityError & {
        response?: SecurityErrorResponse;
    };

    const response = details.response;

    const headerTraceId =
        response?.headers?.get?.('X-Trace-Id') ??
        response?.headers?.['x-trace-id'] ??
        response?.headers?.['X-Trace-Id'];

    const traceId =
        (typeof headerTraceId === 'string' && headerTraceId) ||
        response?.data?.traceId ||
        details.traceId;

    const actualCode =
        response?.data?.code ?? details.code ?? 'UNKNOWN_ERROR';

    if (response?.status === 403 || actualCode === 'FORBIDDEN') {
        return {
            message: 'You do not have permission to perform this action.',
            traceId,
        };
    }

    if (actualCode === 'NETWORK_ERROR' || (!response && !details.code)) {
        return {
            message: 'Unable to reach the server. Check your connection and try again.',
            traceId,
        };
    }

    return {
        message: ERROR_MESSAGES[actualCode] ?? 'Something went wrong. Please try again.',
        traceId,
    };
}

export function useSecurity(isAdmin: boolean) {
    const [policy, setPolicy] = useState<SecurityPolicy | null>(null);
    const [keyList, setKeyList] = useState<SecurityKeyListResponse | null>(null);
    const [loading, setLoading] = useState(true);
    const [refreshing, setRefreshing] = useState(false);
    const [error, setError] = useState<SecurityErrorState | null>(null);
    const [actionError, setActionError] = useState<SecurityErrorState | null>(null);

    const load = useCallback(async (isRefresh = false) => {
        if (isRefresh) {
            setRefreshing(true);
        } else {
            setLoading(true);
        }

        setError(null);

        try {
            const policyResult = await fetchSecurityPolicy();
            setPolicy(policyResult);

            if (isAdmin) {
                const keysResult = await fetchSecurityKeys();
                setKeyList(keysResult);
            } else {
                setKeyList(null);
            }
        } catch (cause) {
            setError(mapSecurityError(cause));
        } finally {
            setLoading(false);
            setRefreshing(false);
        }
    }, [isAdmin]);

    useEffect(() => {
        let active = true;

        const initialLoad = async () => {
            try {
                const policyResult = await fetchSecurityPolicy();
                if (!active) return;
                setPolicy(policyResult);

                if (isAdmin) {
                    const keysResult = await fetchSecurityKeys();
                    if (!active) return;
                    setKeyList(keysResult);
                } else {
                    setKeyList(null);
                }
            } catch (cause) {
                if (active) {
                    setError(mapSecurityError(cause));
                }
            } finally {
                if (active) {
                    setLoading(false);
                }
            }
        };

        void initialLoad();

        return () => {
            active = false;
        };
    }, [isAdmin]);

    const refresh = useCallback(() => load(true), [load]);

    const registerKey = useCallback(async (
        request: RegisterKeyRequest
    ): Promise<RegisterKeyResponse> => {
        setActionError(null);

        try {
            const result = await registerSecurityKey(request);
            if (isAdmin) {
                const updatedKeys = await fetchSecurityKeys();
                setKeyList(updatedKeys);
            }
            return result;
        } catch (cause) {
            const mapped = mapSecurityError(cause);
            setActionError(mapped);
            throw mapped;
        }
    }, [isAdmin]);

    const revokeKey = useCallback(async (
        keyId: string,
        request: RevokeKeyRequest
    ): Promise<void> => {
        setActionError(null);

        try {
            await revokeSecurityKey(keyId, request);

            if (isAdmin) {
                const updatedKeys = await fetchSecurityKeys();
                setKeyList(updatedKeys);
            }
        } catch (cause) {
            const mapped = mapSecurityError(cause);
            setActionError(mapped);
            throw mapped;
        }
    }, [isAdmin]);

    return {
        policy,
        keyList,
        loading,
        refreshing,
        error,
        actionError,
        refresh,
        registerKey,
        revokeKey,
        clearActionError: () => setActionError(null),
    };
}
