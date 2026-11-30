
import React from 'react';

export type ChartSkeletonVariant = 'line' | 'bar' | 'doughnut';

interface ChartSkeletonProps {
    variant?: ChartSkeletonVariant;
    height?: number;
    title?: string;
}

export const ChartSkeleton: React.FC<ChartSkeletonProps> = ({
    variant = 'line',
    height = 240,
    title = 'Chart',
}) => {
    const skeletonColor = '#e2e8f0';

    const renderChart = () => {
        if (variant === 'bar') {
            return (
                <svg
                    viewBox="0 0 400 200"
                    width="100%"
                    height={height}
                    role="presentation"
                >
                    {[60, 100, 140, 90, 170, 120].map((barHeight, index) => (
                        <rect
                            key={index}
                            x={35 + index * 60}
                            y={190 - barHeight}
                            width="32"
                            height={barHeight}
                            rx="5"
                            fill={skeletonColor}
                        />
                    ))}
                </svg>
            );
        }

        if (variant === 'doughnut') {
            return (
                <svg
                    viewBox="0 0 400 200"
                    width="100%"
                    height={height}
                    role="presentation"
                >
                    <circle
                        cx="200"
                        cy="100"
                        r="65"
                        fill="none"
                        stroke={skeletonColor}
                        strokeWidth="28"
                    />
                    <circle
                        cx="200"
                        cy="100"
                        r="65"
                        fill="none"
                        stroke="#cbd5e1"
                        strokeWidth="28"
                        strokeDasharray="100 310"
                        transform="rotate(-90 200 100)"
                    />
                </svg>
            );
        }

        return (
            <svg
                viewBox="0 0 400 200"
                width="100%"
                height={height}
                role="presentation"
            >
                <path
                    d="M 20 170 L 20 20 M 20 170 L 390 170"
                    stroke={skeletonColor}
                    strokeWidth="2"
                    fill="none"
                />
                <path
                    d="M 30 140 L 100 105 L 170 125 L 240 55 L 310 85 L 380 30"
                    stroke={skeletonColor}
                    strokeWidth="8"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    fill="none"
                />
                {[30, 100, 170, 240, 310, 380].map((x, index) => {
                    const y = [140, 105, 125, 55, 85, 30][index];

                    return (
                        <circle
                            key={x}
                            cx={x}
                            cy={y}
                            r="7"
                            fill={skeletonColor}
                        />
                    );
                })}
            </svg>
        );
    };

    return (
        <div
            className="chart-skeleton"
            role="status"
            aria-busy="true"
            aria-label={`Loading ${title}`}
        >
            <span className="chart-skeleton__sr-only">
                Loading {title}...
            </span>

            {renderChart()}
        </div>
    );
};
