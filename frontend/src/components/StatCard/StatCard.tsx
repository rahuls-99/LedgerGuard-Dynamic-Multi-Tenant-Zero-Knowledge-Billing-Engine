
import React from 'react';
import { TrendIndicator } from './TrendIndicator';
import './StatCard.css';

export type StatCardVariant = 'default' | 'compact' | 'breakdown';

export interface StatCardProps {
    title: string;
    value: string | number;
    changePercent?: string | null;
    goodDirection?: 'up' | 'down' | 'neutral';
    comparisonLabel?: string;
    variant?: StatCardVariant;
    loading?: boolean;
    refreshing?: boolean;
    error?: boolean;
    breakdown?: {
        label: string;
        value: string | number;
    }[];
}

export const StatCard: React.FC<StatCardProps> = ({
    title,
    value,
    changePercent,
    goodDirection = 'up',
    comparisonLabel,
    variant = 'default',
    loading = false,
    refreshing = false,
    error = false,
    breakdown = [],
}) => {
    if (loading) {
        return (
            <article className={`stat-card stat-card--${variant}`} aria-busy="true">
                <span className="stat-card__loading">Loading {title}...</span>
            </article>
        );
    }

    if (error) {
        return (
            <article className={`stat-card stat-card--${variant}`} role="alert">
                <h3>{title}</h3>
                <p>Unable to load this information.</p>
            </article>
        );
    }

    return (
        <article className={`stat-card stat-card--${variant}`}>
            <div className="stat-card__header">
                <h3 className="stat-card__title">{title}</h3>

                {refreshing && (
                    <span className="stat-card__refreshing" role="status">
                        Updating...
                    </span>
                )}
            </div>

            <p className="stat-card__value">{value}</p>

            {changePercent !== undefined && (
                <TrendIndicator
                    changePercent={changePercent}
                    goodDirection={goodDirection}
                    comparisonLabel={comparisonLabel}
                />
            )}

            {variant === 'breakdown' && breakdown.length > 0 && (
                <ul className="stat-card__breakdown">
                    {breakdown.map((item, index) => (
                        <li key={`${item.label}-${index}`}>
                            <span>{item.label}</span>
                            <strong>{item.value}</strong>
                        </li>
                    ))}
                </ul>
            )}
        </article>
    );
};
