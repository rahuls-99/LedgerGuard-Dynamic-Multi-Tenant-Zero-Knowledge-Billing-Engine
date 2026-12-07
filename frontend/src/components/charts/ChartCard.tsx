import './ChartCard.css';
import React from 'react';
import {
    ChartSkeleton,
    type ChartSkeletonVariant,
} from './ChartSkeleton';
import {
    ChartEmpty,
    type ChartEmptyReason,
} from './ChartEmpty';
import { ChartError } from './ChartError';

export type ChartCardState =
    | 'loading'
    | 'refreshing'
    | 'empty'
    | 'error'
    | 'ready';

interface ChartCardProps {
    title: string;
    subtitle?: string;
    state?: ChartCardState;
    skeletonVariant?: ChartSkeletonVariant;
    emptyReason?: ChartEmptyReason;
    errorMessage?: string;
    traceId?: string;
    onRetry?: () => void;
    children?: React.ReactNode;
    className?: string;
}

export const ChartCard: React.FC<ChartCardProps> = ({
    title,
    subtitle,
    state = 'ready',
    skeletonVariant = 'line',
    emptyReason = 'no-usage',
    errorMessage,
    traceId,
    onRetry,
    children,
    className = '',
}) => {
    const isRefreshing = state === 'refreshing';

    const renderContent = () => {
        switch (state) {
            case 'loading':
                return (
                    <ChartSkeleton
                        variant={skeletonVariant}
                        title={title}
                    />
                );

            case 'refreshing':
                return (
                    <div className="chart-card__refreshing">
                        <ChartSkeleton
                            variant={skeletonVariant}
                            title={title}
                        />
                        <span role="status">Refreshing chart...</span>
                    </div>
                );

            case 'empty':
                return <ChartEmpty reason={emptyReason} />;

            case 'error':
                return (
                    <ChartError
                        title={`Unable to load ${title}`}
                        message={
                            errorMessage ??
                            'Chart data could not be loaded. Please try again.'
                        }
                        traceId={traceId}
                        onRetry={onRetry}
                    />
                );

            case 'ready':
            default:
                return children;
        }
    };

    return (
        <section
            className={`chart-card ${className}`.trim()}
            aria-label={title}
            aria-busy={state === 'loading' || isRefreshing}
        >
            <header className="chart-card__header">
                <div>
                    <h3 className="chart-card__title">{title}</h3>

                    {subtitle && (
                        <p className="chart-card__subtitle">
                            {subtitle}
                        </p>
                    )}
                </div>
            </header>

            <div className="chart-card__content">
                {renderContent()}
            </div>
        </section>
    );
};

