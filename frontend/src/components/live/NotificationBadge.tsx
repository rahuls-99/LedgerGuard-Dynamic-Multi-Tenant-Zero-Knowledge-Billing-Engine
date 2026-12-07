import React from 'react';
import './NotificationBadge.css';

export interface NotificationBadgeProps {
    count: number;
    max?: number;
}

export const NotificationBadge: React.FC<NotificationBadgeProps> = ({
    count,
    max = 99,
}) => {
    if (count <= 0) {
        return null;
    }

    const displayCount = count > max ? `${max}+` : String(count);

    return (
        <span
            className="notification-badge"
            aria-label={`${count} unread notifications`}
        >
            <span aria-hidden="true">{displayCount}</span>
        </span>
    );
};

export default NotificationBadge;
