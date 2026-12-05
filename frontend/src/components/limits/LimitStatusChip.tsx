import React from 'react';
import type { LimitStatus } from './limitMeterModel';

interface LimitStatusChipProps {
    status: LimitStatus;
    blocking?: boolean;
}

const statusDetails = {
    OK: { label: 'OK', icon: '?', className: 'ok' },
    WARNING: { label: 'Warning', icon: '?', className: 'warning' },
    EXCEEDED: {
        label: 'Limit exceeded',
        icon: '?',
        className: 'exceeded',
    },
};

export const LimitStatusChip: React.FC<LimitStatusChipProps> = ({
    status,
    blocking = false,
}) => {
    const details = blocking
        ? { label: 'Limit reached', icon: '??', className: 'blocking' }
        : statusDetails[status];

    return (
        <span
            className={`limit-meter__status limit-meter__status--${details.className}`}
        >
            <span aria-hidden="true">{details.icon}</span>
            {details.label}
        </span>
    );
};
