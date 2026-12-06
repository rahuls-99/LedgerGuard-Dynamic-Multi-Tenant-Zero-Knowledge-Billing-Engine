
import type { SecurityKeyListResponse } from '../../types/security';
import type { SecurityErrorState } from '../../hooks/useSecurity';
import KeyRow from './KeyRow';

interface KeyTableProps {
    keyList: SecurityKeyListResponse | null;
    loading: boolean;
    refreshing: boolean;
    error: SecurityErrorState | null;
    onRetry: () => void;
    onRevoke: (key: SecurityKeyListResponse['keys'][number]) => void;
}

export default function KeyTable({
    keyList,
    loading,
    refreshing,
    error,
    onRetry,
    onRevoke,
}: KeyTableProps) {
    if (loading) {
        return (
            <section aria-label="Loading API keys" aria-busy="true">
                <p>Loading API keys...</p>
                <div className="security-key-table__skeleton" />
                <div className="security-key-table__skeleton" />
                <div className="security-key-table__skeleton" />
            </section>
        );
    }

    if (error && !keyList) {
        return (
            <section role="alert" className="security-key-table__error">
                <h3>Unable to load API keys</h3>
                <p>{error.message}</p>
                {error.traceId && <p>Trace ID: {error.traceId}</p>}
                <button type="button" onClick={onRetry}>
                    Retry
                </button>
            </section>
        );
    }

    if (!keyList || keyList.keys.length === 0) {
        return (
            <section className="security-key-table__empty">
                <h3>No API keys registered</h3>
                <p>Register a public key to get started.</p>
            </section>
        );
    }

    return (
        <section
            className="security-key-table"
            aria-label="Registered API keys"
            aria-busy={refreshing}
        >
            {refreshing && (
                <p role="status">Refreshing API keys...</p>
            )}

            {error && (
                <div role="alert">
                    <p>{error.message}</p>
                    {error.traceId && <p>Trace ID: {error.traceId}</p>}
                    <button type="button" onClick={onRetry}>
                        Retry
                    </button>
                </div>
            )}

            <p>
                {keyList.activeKeyCount} of {keyList.maximumActiveKeys} active keys
            </p>

            <div className="security-key-table__scroll">
                <table>
                    <thead>
                        <tr>
                            <th scope="col">Label</th>
                            <th scope="col">Key ID</th>
                            <th scope="col">Fingerprint</th>
                            <th scope="col">Size</th>
                            <th scope="col">Status</th>
                            <th scope="col">Created (UTC)</th>
                            <th scope="col">Expires (UTC)</th>
                            <th scope="col">Last used (UTC)</th>
                            <th scope="col">Action</th>
                        </tr>
                    </thead>

                    <tbody>
                        {keyList.keys.map((key) => (
                            <KeyRow
                                key={key.keyId}
                                securityKey={key}
                                onRevoke={onRevoke}
                            />
                        ))}
                    </tbody>
                </table>
            </div>
        </section>
    );
}
