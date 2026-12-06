import React from 'react';
import './LimitCapRow.css';

interface LimitCapRowProps {
    label: string;
    value: string;
    description?: string;
    enforced: boolean;
}

export const LimitCapRow: React.FC<LimitCapRowProps> = ({
    label,
    value,
    description,
    enforced,
}) => {
    return (
        <dl className="limit-cap-row">
            <div className="limit-cap-row__content">
                <dt className="limit-cap-row__label">{label}</dt>
                <dd className="limit-cap-row__value">{value}</dd>
                {description && (
                    <dd className="limit-cap-row__description">
                        {description}
                    </dd>
                )}
            </div>
            <div className="limit-cap-row__meta">
                <dd className="limit-cap-row__type">
                    {enforced ? 'Enforced limit' : 'Informational limit'}
                </dd>
            </div>
        </dl>
    );
};
