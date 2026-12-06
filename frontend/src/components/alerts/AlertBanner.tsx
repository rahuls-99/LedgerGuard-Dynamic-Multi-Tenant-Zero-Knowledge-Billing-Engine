
import React, { createElement, useId, useRef } from 'react';
import {
  getSeverityModel,
  type BannerSeverity,
} from './severityModel';
import TechnicalDetails from './TechnicalDetails';
import './AlertBanner.css';

export type BannerAction = {
  label: string;
  onClick?: () => void;
  href?: string;
  variant?: 'primary' | 'secondary';
};

export type AlertBannerDetails = {
  code?: string;
  traceId?: string;
  httpStatus?: number;
  serverTimeLabel?: string;
};

export type AlertBannerProps = {
  id?: string;
  severity: BannerSeverity;
  title: string;
  children?: React.ReactNode;
  steps?: string[];
  details?: AlertBannerDetails;
  actions?: BannerAction[];
  dismissible?: boolean;
  persistent?: boolean;
  onDismiss?: () => void;
  announce?: boolean;
  variant?: 'banner' | 'inline' | 'compact';
  icon?: boolean;
  headingLevel?: 2 | 3 | 4;
};

const ICON_SYMBOLS: Record<BannerSeverity, string> = {
  info: 'ⓘ',
  success: '✓',
  warning: '⚠',
  error: '✕',
  critical: '⛔',
};

export function AlertBanner({
  id,
  severity,
  title,
  children,
  steps,
  details,
  actions,
  dismissible = false,
  persistent = false,
  onDismiss,
  announce = true,
  variant = 'banner',
  icon = true,
  headingLevel = 2,
}: AlertBannerProps) {
  const generatedId = useId();
  const bannerRef = useRef<HTMLElement>(null);
  const model = getSeverityModel(severity);
  const Heading = `h${headingLevel}` as const;
  const titleId = `${id ?? generatedId}-title`;

  const canDismiss = dismissible && !persistent;

  const handleDismiss = () => {
    const banner = bannerRef.current;
    const region = banner?.closest(
      '[aria-label="Notifications and alerts"]',
    );

    if (region) {
      const focusable = region.querySelectorAll<HTMLElement>(
        'button:not(:disabled), a[href], input:not(:disabled), ' +
        'select:not(:disabled), textarea:not(:disabled), ' +
        '[tabindex]:not([tabindex="-1"])',
      );

      const nextElement = Array.from(focusable).find(
        (element) => !banner?.contains(element),
      );

      if (nextElement) {
        nextElement.focus();
      } else {
        (region as HTMLElement).setAttribute('tabindex', '-1');
        (region as HTMLElement).focus();
      }
    }

    onDismiss?.();
  };

  const hasDetails = Boolean(
    details?.code ||
    details?.traceId ||
    details?.httpStatus !== undefined ||
    details?.serverTimeLabel,
  );

  return (
    <section
      id={id}
      ref={bannerRef}
      className={[
        'alert-banner',
        `alert-banner--${model.tone}`,
        `alert-banner--${variant}`,
      ].join(' ')}
      role={announce ? model.role : undefined}
      aria-labelledby={titleId}
    >
      <div className="alert-banner__layout">
        {icon && (
          <span
            className="alert-banner__icon"
            aria-hidden="true"
          >
            {ICON_SYMBOLS[severity]}
          </span>
        )}

        <div className="alert-banner__content">
          <div className="alert-banner__heading">
            <span className="alert-banner__severity">
              {model.label}
            </span>

            {createElement(
              Heading,
              {
                id: titleId,
                className: 'alert-banner__title',
              },
              title,
            )}
          </div>

          {children && (
            <div className="alert-banner__message">
              {children}
            </div>
          )}

          {variant !== 'compact' && steps && steps.length > 0 && (
            <div className="alert-banner__steps">
              <p className="alert-banner__section-title">
                What you can do
              </p>
              <ol>
                {steps.map((step, index) => (
                  <li key={`${index}-${step}`}>{step}</li>
                ))}
              </ol>
            </div>
          )}

          {hasDetails && details && (
            <TechnicalDetails details={details} />
          )}

          {actions && actions.length > 0 && (
            <div className="alert-banner__actions">
              {actions.map((action, index) =>
                action.href ? (
                  <a
                    key={`${action.label}-${index}`}
                    className={`alert-banner__action alert-banner__action--${action.variant ?? (index === 0 ? 'primary' : 'secondary')}`}
                    href={action.href}
                  >
                    {action.label}
                  </a>
                ) : (
                  <button
                    key={`${action.label}-${index}`}
                    type="button"
                    className={`alert-banner__action alert-banner__action--${action.variant ?? (index === 0 ? 'primary' : 'secondary')}`}
                    onClick={action.onClick}
                  >
                    {action.label}
                  </button>
                ),
              )}
            </div>
          )}
        </div>

        {canDismiss && (
          <button
            type="button"
            className="alert-banner__dismiss"
            aria-label={`Dismiss ${model.label.toLowerCase()} alert`}
            onClick={handleDismiss}
          >
            <span aria-hidden="true">×</span>
          </button>
        )}
      </div>
    </section>
  );
}

export default AlertBanner;
