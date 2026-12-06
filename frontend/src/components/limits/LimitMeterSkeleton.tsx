import React from 'react';

export const LimitMeterSkeleton: React.FC = () => {
    return (
        <div
            className="limit-meter limit-meter--skeleton"
            aria-hidden="true"
        >
            <span className="limit-meter__skeleton-line" />
            <span className="limit-meter__skeleton-line limit-meter__skeleton-line--short" />
            <span className="limit-meter__skeleton-bar" />
        </div>
    );
};
