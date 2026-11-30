
import React from 'react';

export type ChartEmptyReason =
    | 'no-usage'
    | 'no-results'
    | 'zero-values'
    | 'not-available';

interface ChartEmptyProps {
    reason?: ChartEmptyReason;
    title?: string;
    message?: string;
}

const emptyMessages: Record<
    ChartEmptyReason,
    { title: string; message: string }
> = {
    'no-usage': {
        title: 'No usage yet',
        message: 'Usage data will appear here once activity is recorded.',
    },
    'no-results': {
        title: 'No results found',
        message: 'Try changing your filters or date range.',
    },
    'zero-values': {
        title: 'Nothing to display',
        message: 'All chart values are currently zero.',
    },
    'not-available': {
        title: 'Data not available',
        message: 'Chart data is currently unavailable. Please check again later.',
    },
};

export const ChartEmpty: React.FC<ChartEmptyProps> = ({
    reason = 'no-usage',
    title,
    message,
}) => {
    const content = emptyMessages[reason];

    return (
        <div
            className="chart-empty"
            role="status"
            aria-live="polite"
        >
            <div className="chart-empty__icon" aria-hidden="true">
                <svg
                    viewBox="0 0 48 48"
                    width="48"
                    height="48"
                    fill="none"
                >
                    <rect
                        x="5"
                        y="5"
                        width="38"
                        height="38"
                        rx="8"
                        stroke="currentColor"
                        strokeWidth="2"
                    />
                    <path
                        d="M14 32L21 24L27 29L35 17"
                        stroke="currentColor"
                        strokeWidth="2.5"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                    />
                </svg>
            </div>

            <h3>{title ?? content.title}</h3>
            <p>{message ?? content.message}</p>
        </div>
    );
};
