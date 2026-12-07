
import React from 'react';
import {
    ErrorState,
    type ErrorStateVariant,
} from '../ErrorState';

interface ChartErrorProps {
    title?: string;
    message?: string;
    traceId?: string;
    onRetry?: () => void;
    variant?: ErrorStateVariant;
}

export const ChartError: React.FC<ChartErrorProps> = ({
    title = 'Unable to load chart',
    message = 'Something went wrong while loading chart data. Please try again.',
    traceId,
    onRetry,
    variant = 'generic',
}) => {
    return (
        <div className="chart-error">
            <ErrorState
                title={title}
                message={message}
                traceId={traceId}
                onRetry={onRetry}
                variant={variant}
            />
        </div>
    );
};

