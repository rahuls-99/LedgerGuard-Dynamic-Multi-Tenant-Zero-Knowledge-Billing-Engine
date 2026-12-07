import { useEffect, useRef, useState } from 'react';

export type RetryCountdownProps = {
  seconds: number;
  onElapsed?: () => void;
  label?: string;
};

function formatRemaining(seconds: number): string {
  if (seconds > 3600) {
    return 'More than 1 hour';
  }

  if (seconds >= 60) {
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;

    return remainingSeconds > 0
      ? `${minutes}m ${remainingSeconds}s`
      : `${minutes}m`;
  }

  return `${seconds} second${seconds === 1 ? '' : 's'}`;
}

export function RetryCountdown({
  seconds,
  onElapsed,
  label = 'Retry available',
}: RetryCountdownProps) {
  const validSeconds =
    Number.isFinite(seconds) &&
    Number.isInteger(seconds) &&
    seconds > 0;

  const [remaining, setRemaining] = useState(
    validSeconds ? seconds : 0,
  );

  const [announcement, setAnnouncement] = useState(
    validSeconds
      ? `Please wait ${formatRemaining(seconds)} before retrying.`
      : 'You can try again now.',
  );

  const onElapsedRef = useRef(onElapsed);

  useEffect(() => {
    onElapsedRef.current = onElapsed;
  }, [onElapsed]);

  useEffect(() => {
    if (!validSeconds) {
      setRemaining(0);
      setAnnouncement('You can try again now.');
      onElapsedRef.current?.();
      return;
    }

    const deadline = Date.now() + seconds * 1000;
    let elapsedCalled = false;
    let announcedTenSeconds = false;

    setRemaining(seconds);
    setAnnouncement(
      `Please wait ${formatRemaining(seconds)} before retrying.`,
    );

    const updateCountdown = () => {
      const millisecondsLeft = deadline - Date.now();
      const nextRemaining = Math.max(
        0,
        Math.ceil(millisecondsLeft / 1000),
      );

      setRemaining(nextRemaining);

      if (nextRemaining <= 0) {
        if (!elapsedCalled) {
          elapsedCalled = true;
          setAnnouncement('You can try again now.');
          onElapsedRef.current?.();
        }

        return true;
      }

      if (nextRemaining <= 10 && !announcedTenSeconds) {
        announcedTenSeconds = true;
        setAnnouncement(
          `${nextRemaining} seconds remaining before retry.`,
        );
      }

      return false;
    };

    const timer = window.setInterval(() => {
      if (updateCountdown()) {
        window.clearInterval(timer);
      }
    }, 1000);

    return () => {
      window.clearInterval(timer);
    };
  }, [seconds, validSeconds]);

  return (
    <div className="retry-countdown">
      <span className="retry-countdown__label">
        {label}:{' '}
        <span aria-hidden="true">
          {remaining > 0
            ? formatRemaining(remaining)
            : 'Available now'}
        </span>
      </span>

      <span
        className="retry-countdown__announcement"
        role="status"
        aria-live="polite"
        aria-atomic="true"
      >
        {announcement}
      </span>
    </div>
  );
}

export default RetryCountdown;
