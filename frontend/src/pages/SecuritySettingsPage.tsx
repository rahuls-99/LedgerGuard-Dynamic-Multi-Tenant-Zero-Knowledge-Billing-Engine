
import { useAuth } from '../context/AuthContext';
import { useSecurity } from '../hooks/useSecurity';
import SecuritySettingsView from '../components/security/SecuritySettingsView';
import '../components/security/security.css';
import CopyableValue from '../components/security/CopyableValue';

export default function SecuritySettingsPage() {
    const { hasRole } = useAuth();
    const isAdmin = hasRole('ADMIN');

    const {
        policy,
        keyList,
        loading,
        refreshing,
        error,
        actionError,
        refresh,
        registerKey,
        revokeKey,
        clearActionError,
    } = useSecurity(isAdmin);

    if (loading && !policy) {
        return (
            <main className="security-settings">
                <h1>Security Settings</h1>
                <p role="status">Loading security settings...</p>
            </main>
        );
    }

    if (!policy && error) {
        return (
            <main className="security-settings">
                <h1>Security Settings</h1>
                <div role="alert">
                    <p>{error.message}</p>
                    {error.traceId && (
    <p>
        Trace ID: <CopyableValue value={error.traceId} label="trace ID" />
    </p>
)}
                    <button type="button" onClick={refresh}>
                        Retry
                    </button>
                </div>
            </main>
        );
    }

    if (!policy) {
        return (
            <main className="security-settings">
                <h1>Security Settings</h1>
                <p role="status">Security policy is not available.</p>
                <button type="button" onClick={refresh}>
                    Retry
                </button>
            </main>
        );
    }

    return (
        <SecuritySettingsView
            data={{
                policy,
                keyList: isAdmin ? keyList : null,
                isAdmin,
            }}
            loading={loading}
            refreshing={refreshing}
            error={error}
            actionError={actionError}
            onRetry={refresh}
            onRegister={registerKey}
            onRevoke={revokeKey}
            onClearActionError={clearActionError}
        />
    );
}
