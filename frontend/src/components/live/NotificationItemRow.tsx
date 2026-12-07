import React from 'react';
import './NotificationItemRow.css';

export type NotificationItem = {
    id: string;
    status: 'SUCCESS' | 'FAILED' | 'ROLLED_BACK';
    typeLabel: string;
    transactionId: string;
    transactionIdShort: string;
    amountLabel: string;
    timeIso: string;
    timeLabel: string;
    read: boolean;
    href?: string;
};

export interface NotificationItemRowProps {
    item: NotificationItem;
    onSelect: (item: NotificationItem) => void;
}

export const NotificationItemRow: React.FC<NotificationItemRowProps> = ({
    item,
    onSelect,
}) => {
    const statusLabel = {
        SUCCESS: 'Success',
        FAILED: 'Failed',
        ROLLED_BACK: 'Rolled back',
    }[item.status];

    const content = (
        <>
            <span
                className={`notification-item__status notification-item__status--${item.status.toLowerCase()}`}
            >
                {statusLabel}
            </span>

            <span className="notification-item__type">
                {item.typeLabel}
            </span>

            <span className="notification-item__transaction">
                Transaction: {item.transactionIdShort}
            </span>

            <span className="notification-item__amount">
                {item.amountLabel}
            </span>

            <time
                className="notification-item__time"
                dateTime={item.timeIso}
            >
                {item.timeLabel}
            </time>
        </>
    );

    return (
        <button
            type="button"
            className={`notification-item${item.read ? ' notification-item--read' : ' notification-item--unread'}`}
            onClick={() => onSelect(item)}
            aria-label={`${statusLabel}: ${item.typeLabel}, transaction ${item.transactionIdShort}, ${item.amountLabel}, ${item.timeLabel}`}
        >
            {content}
        </button>
    );
};

export default NotificationItemRow;
