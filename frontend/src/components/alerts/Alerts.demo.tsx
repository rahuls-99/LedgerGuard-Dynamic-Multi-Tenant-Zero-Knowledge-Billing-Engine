
import { useState } from 'react';
import {
  AlertBanner,
  InlineAlert,
  SecurityErrorBanner,
  BannerProvider,
  BannerRegion,
  useBanners,
} from './index';

function BannerExamples() {
  const { show, clear } = useBanners();

  const addExamples = () => {
    show({
      severity: 'critical',
      title: 'Critical security alert',
      children: 'Request signing validation failed.',
      details: {
        code: 'SIGNATURE_MISMATCH',
        traceId: 'trace-critical-2026-001',
      },
    });

    show({
      severity: 'error',
      title: 'Transaction rejected',
      children: 'The server rejected this request.',
      details: {
        code: 'HEADERS_MISSING',
        traceId: 'trace-error-2026-002',
      },
    });

    show({
      severity: 'warning',
      title: 'Clock synchronization warning',
      children: 'Check your system clock.',
    });

    show({
      severity: 'info',
      title: 'Information',
      children: 'Your security settings are available.',
    });

    show({
      severity: 'success',
      title: 'Operation successful',
      children: 'The operation completed successfully.',
    });
  };

  return (
    <section>
      <h2>Global banner examples</h2>
      <button type="button" onClick={addExamples}>
        Show all five severities
      </button>
      <button type="button" onClick={() => clear()}>
        Clear all banners
      </button>
    </section>
  );
}

export default function AlertsDemo() {
  const [showPersistent, setShowPersistent] = useState(true);

  return (
    <BannerProvider>
      <main className="alerts-demo">
        <h1>LedgerGuard Alerts Demo</h1>

        <BannerRegion />

        <section>
          <h2>Alert severity examples</h2>

          {(['info', 'success', 'warning', 'error', 'critical'] as const).map(
            (severity) => (
              <AlertBanner
                key={severity}
                severity={severity}
                title={`${severity.toUpperCase()} example`}
              >
                This is an example of a {severity} alert.
              </AlertBanner>
            ),
          )}
        </section>

        <section>
          <h2>Inline alerts</h2>

          <InlineAlert severity="info" title="Information">
            Review your security settings.
          </InlineAlert>

          <InlineAlert severity="warning" title="Warning">
            Your signing key needs attention.
          </InlineAlert>
        </section>

        <section>
          <h2>Security error and retry countdown</h2>

        <SecurityErrorBanner
  title="Request temporarily rejected"
  details={{
    code: 'TIMESTAMP_SKEW',
    traceId: 'trace-demo-2026-003',
  }}
  retryAfterSeconds={12}
  onRetry={() => window.alert('Retry action triggered')}
>
  The server asked you to wait before retrying.
</SecurityErrorBanner>
        </section>

        <section>
          <h2>Persistent alert</h2>

          <button
            type="button"
            onClick={() => setShowPersistent((value) => !value)}
          >
            Toggle persistent alert
          </button>

          {showPersistent && (
            <AlertBanner
              severity="warning"
              title="Persistent warning"
              persistent
              dismissible={false}
            >
              This alert remains visible until the parent removes it.
            </AlertBanner>
          )}
        </section>

        <BannerExamples />
      </main>
    </BannerProvider>
  );
}
