
import React, { useId } from 'react';
import {
    buildSummary,
    validatePercentValue,
    type LimitStatus,
} from './limitMeterModel';
import { LimitMeterSkeleton } from './LimitMeterSkeleton';
import './LimitMeter.css';

export type { LimitStatus };

export interface LimitMeterProps {
    label: string;
    usedLabel: string;
    limitLabel: string;
    remainingLabel?: string;
    percentLabel: string;
    percentValue: string;
    status: LimitStatus;
    blocking?: boolean;
    enforced?: boolean;
    periodLabel: string;
    variant?: 'default' | 'compact';
    loading?: boolean;
    refreshing?: boolean;
}

const statusDetails = {
    OK: { label: 'OK', icon: '✓', className: 'ok' },
    WARNING: { label: 'Warning', icon: '!', className: 'warning' },
    EXCEEDED: {
        label: 'Limit exceeded',
        icon: '✕',
        className: 'exceeded',
    },
};

export const LimitMeter: React.FC<LimitMeterProps> = (props) => {
    const labelId = useId();

    const {
        label,
        usedLabel,
        limitLabel,
        remainingLabel,
        percentLabel,
        percentValue,
        status,
        blocking = false,
        enforced = false,
        periodLabel,
        variant = 'default',
        loading = false,
        refreshing = false,
    } = props;

    if (loading) {
        return (
            <div className="limit-meter" aria-busy="true">
                <LimitMeterSkeleton />
            </div>
        );
    }

    const validPercent = validatePercentValue(percentValue);
    const details = statusDetails[status];

    const displayedStatus = blocking
        ? { label: 'Limit reached', icon: '🔒', className: 'blocking' }
        : details;

    const summary = buildSummary(props);

    return (
        <section
            className={[
                'limit-meter',
                `limit-meter--${variant}`,
                `limit-meter--${details.className}`,
                blocking ? 'limit-meter--blocking' : '',
                refreshing ? 'limit-meter--refreshing' : '',
            ].filter(Boolean).join(' ')}
            role="group"
            aria-labelledby={labelId}
            aria-busy={refreshing ? 'true' : undefined}
        >
            <div className="limit-meter__header">
                <h3 className="limit-meter__label" id={labelId}>
                    {label}
                </h3>

                {refreshing && (
                    <span className="limit-meter__sr-only" role="status">
                        Updating
                    </span>
                )}
            </div>

            <div className="limit-meter__values">
                <span>Used: {usedLabel}</span>
                <span>Limit: {limitLabel}</span>
            </div>

            {remainingLabel && (
                <div className="limit-meter__remaining">
                    Remaining: {remainingLabel}
                </div>
            )}

            {validPercent ? (
                <div className="limit-meter__track" aria-hidden="true">
                    <div
                        className="limit-meter__fill"
                        style={{
                            '--limit-p': percentValue,
                        } as React.CSSProperties}
                    />
                </div>
            ) : (
                <p className="limit-meter__unavailable">
                    Usage unavailable
                </p>
            )}

            <div className="limit-meter__status-row">
                <span
                    className={`limit-meter__status limit-meter__status--${displayedStatus.className}`}
                >
                    <span aria-hidden="true">{displayedStatus.icon}</span>
                    {displayedStatus.label}
                </span>

                {validPercent && <span>{percentLabel}</span>}
            </div>

            {blocking && (
                <p className="limit-meter__blocked">
                    Charges blocked
                </p>
            )}

            <div className="limit-meter__values">
                <span>
                    {enforced ? 'Enforced limit' : 'Informational limit'}
                </span>
                <span className="limit-meter__period">{periodLabel}</span>
            </div>

            <p className="limit-meter__sr-only">{summary}</p>
        </section>
    );
};
