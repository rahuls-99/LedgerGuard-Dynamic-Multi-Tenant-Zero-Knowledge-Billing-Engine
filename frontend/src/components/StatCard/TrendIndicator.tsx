
import React from 'react';
import { getTrend } from './trend';
import './StatCard.css';

type GoodDirection = 'up' | 'down' | 'neutral';

interface TrendIndicatorProps {
    changePercent: string | null | undefined;
    goodDirection?: GoodDirection;
    comparisonLabel?: string;
}

export const TrendIndicator: React.FC<TrendIndicatorProps> = ({
    changePercent,
    goodDirection = 'up',
    comparisonLabel = 'compared with previous period',
}) => {
    const trend = getTrend(changePercent);

    let status = 'neutral';
    let arrow = '';

    if (trend.direction === 'up') {
        arrow = '\u2191';
        status =
            goodDirection === 'up'
                ? 'good'
                : goodDirection === 'down'
                  ? 'bad'
                  : 'neutral';
    } else if (trend.direction === 'down') {
        arrow = '\u2193';
        status =
            goodDirection === 'down'
                ? 'good'
                : goodDirection === 'up'
                  ? 'bad'
                  : 'neutral';
    } else if (trend.direction === 'flat') {
        arrow = '\u2192';
    }

    const accessibleMessage =
        trend.direction === 'unavailable'
            ? 'No previous data'
            : `${trend.direction} ${trend.displayValue} ${comparisonLabel}. ${
                  status === 'good'
                      ? 'Positive result.'
                      : status === 'bad'
                        ? 'Negative result.'
                        : 'Neutral result.'
              }`;

    return (
        <span className={`trend-indicator trend-indicator--${status}`}>
            {trend.direction !== 'unavailable' && (
                <span aria-hidden="true">{arrow}</span>
            )}

            <span aria-hidden="true">{trend.displayValue}</span>

            <span className="trend-indicator__sr-only">
                {accessibleMessage}
            </span>
        </span>
    );
};
