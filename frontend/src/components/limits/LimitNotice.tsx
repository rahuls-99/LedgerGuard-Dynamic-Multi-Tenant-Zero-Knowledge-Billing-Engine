import React from 'react';
import './LimitNotice.css';

export type LimitNoticeVariant =
    | 'info'
    | 'warning'
    | 'blocked'
    | 'declined';

interface LimitNoticeProps {
    variant: LimitNoticeVariant;
    title: string;
    message: string;
    announce?: boolean;
    actionLabel?: string;
    onAction?: () => void;
}

export const LimitNotice: React.FC<LimitNoticeProps> = ({
    variant,
    title,
    message,
    announce = true,
    actionLabel,
    onAction,
}) => {
    const alertRole =
        variant === 'blocked' || variant === 'declined'
            ? 'alert'
            : 'status';

    return (
        <div
            className={`limit-notice limit-notice--${variant}`}
            role={announce ? alertRole : undefined}
        >
            <div className="limit-notice__content">
                <strong className="limit-notice__title">{title}</strong>
                <p className="limit-notice__message">{message}</p>
            </div>

            {actionLabel && onAction && (
                <button
                    type="button"
                    className="limit-notice__action"
                    onClick={onAction}
                >
                    {actionLabel}
                </button>
            )}
        </div>
    );
};
