
import { useState } from 'react';
import CopyableValue from './CopyableValue';
import type {
    SecurityKey,
    SecurityPageData,
    RegisterKeyResponse,
} from '../../types/security';
import {
    PolicyCard,
    KeyTable,
    RegisterKeyDialog,
    RevokeKeyDialog,
    SecurityNotice,
    SigningHelpCard,
} from './index';
import type { SecurityErrorState } from '../../hooks/useSecurity';

interface SecuritySettingsViewProps {
    data: SecurityPageData;
    loading: boolean;
    refreshing: boolean;
    error: SecurityErrorState | null;
    actionError: SecurityErrorState | null;
    onRetry: () => void;
    onRegister: (request: {
        label: string;
        publicKeyPem: string;
        lifetimeDays: number;
    }) => Promise<RegisterKeyResponse>;
    onRevoke: (
        keyId: string,
        request: {
            reason: 'LOST' | 'COMPROMISED' | 'ROTATED' | 'OTHER';
            note?: string;
        }
    ) => Promise<void>;
    onClearActionError: () => void;
}

export default function SecuritySettingsView({
    data,
    loading,
    refreshing,
    error,
    actionError,
    onRetry,
    onRegister,
    onRevoke,
    onClearActionError,
}: SecuritySettingsViewProps) {
    const [registerOpen, setRegisterOpen] = useState(false);
    const [selectedKey, setSelectedKey] = useState<SecurityKey | null>(null);

    const handleRegister = async (request: {
        label: string;
        publicKeyPem: string;
        lifetimeDays: number;
    }) => {
        return onRegister(request);
    };

    const handleRevoke = async (
        keyId: string,
        request: {
            reason: 'LOST' | 'COMPROMISED' | 'ROTATED' | 'OTHER';
            note?: string;
        }
    ) => {
        await onRevoke(keyId, request);
        setSelectedKey(null);
    };

    return (
        <main className="security-settings">
            <header className="security-settings__header">
                <h1>Security Settings</h1>
                <p>
                    Manage your organization's request-signing policy and API public keys.
                </p>
            </header>

            {data.policy && (
                <PolicyCard policy={data.policy} />
            )}

            <section aria-labelledby="security-keys-heading">
                <h2 id="security-keys-heading">API public keys</h2>

                {data.isAdmin ? (
                    <>
                        {actionError && (
                            <div role="alert">
                                <p>{actionError.message}</p>

                                {actionError.traceId && (
                                    <p>
                                        Trace ID:{' '}
                                        <CopyableValue
                                            value={actionError.traceId}
                                            label="trace ID"
                                        />
                                    </p>
                                )}

                                <button
                                    type="button"
                                    onClick={onClearActionError}
                                >
                                    Dismiss
                                </button>
                            </div>
                        )}

                        <button
                            type="button"
                            onClick={() => setRegisterOpen(true)}
                            disabled={Boolean(data.keyList?.limitReached)}
                        >
                            Register key
                        </button>

                        <KeyTable
                            keyList={data.keyList}
                            loading={loading}
                            refreshing={refreshing}
                            error={error}
                            onRetry={onRetry}
                            onRevoke={setSelectedKey}
                        />

                        <RegisterKeyDialog
                            open={registerOpen}
                            onClose={() => setRegisterOpen(false)}
                            onRegister={handleRegister}
                        />

                        <RevokeKeyDialog
                            open={Boolean(selectedKey)}
                            keyItem={selectedKey}
                            onCancel={() => setSelectedKey(null)}
                            onRevoke={handleRevoke}
                        />
                    </>
                ) : (
                    <SecurityNotice />
                )}
            </section>

            <SigningHelpCard />
        </main>
    );
}
