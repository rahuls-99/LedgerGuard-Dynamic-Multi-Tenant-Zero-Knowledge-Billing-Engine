
import React from 'react';
import AlertBanner, {
  type AlertBannerProps,
} from './AlertBanner';
import RetryCountdown from './RetryCountdown';

export type SecurityErrorBannerProps = Omit<
  AlertBannerProps,
  'severity'
> & {
  severity?: 'warning' | 'error';
  nothingChargedNote?: boolean;
  retryAfterSeconds?: number;
  onRetry?: () => void;
};

export function SecurityErrorBanner({
  severity = 'error',
  nothingChargedNote = true,
  retryAfterSeconds,
  onRetry,
  children,
  actions,
  ...props
}: SecurityErrorBannerProps) {
  const [retryReady, setRetryReady] = React.useState(
    retryAfterSeconds === undefined ||
      !Number.isInteger(retryAfterSeconds) ||
      retryAfterSeconds <= 0,
  );

  React.useEffect(() => {
    setRetryReady(
      retryAfterSeconds === undefined ||
        !Number.isInteger(retryAfterSeconds) ||
        retryAfterSeconds <= 0,
    );
  }, [retryAfterSeconds]);

  const retryAction =
    onRetry && retryAfterSeconds !== undefined
      ? [
          {
            label: 'Retry',
            onClick: onRetry,
            variant: 'primary' as const,
          },
        ]
      : [];

  return (
    <AlertBanner
      {...props}
      severity={severity}
      actions={[
        ...retryAction.filter(() => retryReady),
        ...(actions ?? []),
      ]}
    >
      <div className="security-error-banner__message">
        {children}

        {nothingChargedNote && (
          <p className="security-error-banner__no-charge">
            No transaction was created. Nothing was charged.
          </p>
        )}

        {retryAfterSeconds !== undefined && (
          <RetryCountdown
            seconds={retryAfterSeconds}
            onElapsed={() => setRetryReady(true)}
            label="Retry available"
          />
        )}
      </div>
    </AlertBanner>
  );
}

export default SecurityErrorBanner;
