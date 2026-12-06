
import { useState } from 'react';
import type { AlertBannerDetails } from './AlertBanner';

export type TechnicalDetailsProps = {
  details: AlertBannerDetails;
};

type CopyState = Record<string, string>;

export function TechnicalDetails({
  details,
}: TechnicalDetailsProps) {
  const [copyState, setCopyState] = useState<CopyState>({});

  const items = [
    { label: 'Code', value: details.code },
    { label: 'Trace ID', value: details.traceId },
    {
      label: 'HTTP status',
      value:
        details.httpStatus === undefined
          ? undefined
          : String(details.httpStatus),
    },
    { label: 'Server time', value: details.serverTimeLabel },
  ].filter(
    (item): item is { label: string; value: string } =>
      item.value !== undefined && item.value !== '',
  );

  const copyValue = async (label: string, value: string) => {
    try {
      if (navigator.clipboard?.writeText) {
        await navigator.clipboard.writeText(value);
      } else {
        const textArea = document.createElement('textarea');
        textArea.value = value;
        textArea.setAttribute('readonly', '');
        textArea.style.position = 'fixed';
        textArea.style.opacity = '0';
        document.body.appendChild(textArea);
        textArea.select();

        const copied = document.execCommand('copy');
        textArea.remove();

        if (!copied) {
          throw new Error('Clipboard copy was not successful.');
        }
      }

      setCopyState((previous) => ({
        ...previous,
        [label]: 'Copied',
      }));
    } catch {
      setCopyState((previous) => ({
        ...previous,
        [label]: 'Unable to copy. Please select the value manually.',
      }));
    }
  };

  return (
    <details className="technical-details">
      <summary>Technical details</summary>

      <dl className="technical-details__list">
        {items.map(({ label, value }) => (
          <div className="technical-details__item" key={label}>
            <dt>{label}</dt>
            <dd>
              <code>{value}</code>
              <button
                type="button"
                onClick={() => void copyValue(label, value)}
                aria-label={`Copy ${label}`}
              >
                Copy
              </button>
              <span
                className="technical-details__announcement"
                role="status"
                aria-live="polite"
              >
                {copyState[label] ?? ''}
              </span>
            </dd>
          </div>
        ))}
      </dl>
    </details>
  );
}

export default TechnicalDetails;
