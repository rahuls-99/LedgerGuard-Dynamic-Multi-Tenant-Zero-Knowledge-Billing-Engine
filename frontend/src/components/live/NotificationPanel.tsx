import React from 'react';
import {
    NotificationItemRow,
    type NotificationItem,
} from './NotificationItemRow';
import './NotificationPanel.css';
import './NotificationItemRow.css';

export interface NotificationPanelProps {
    items: NotificationItem[];
    onMarkAllRead: () => void;
    onMarkRead: (id: string) => void;
    onClear: () => void;
    onItemSelect?: (item: NotificationItem) => void;
    maxItems?: number;
    onClose: () => void;
}

export const NotificationPanel: React.FC<NotificationPanelProps> = ({
    items,
    onMarkAllRead,
    onMarkRead,
    onClear,
    onItemSelect,
    maxItems = 50,
    onClose,
}) => {
    const visibleItems = items.slice(0, maxItems);

    const handleSelect = (item: NotificationItem) => {
        if (!item.read) {
            onMarkRead(item.id);
        }

        onItemSelect?.(item);
        onClose();
    };

    return (
        <section
            className="notification-panel"
            role="dialog"
            aria-label="Notifications"
            aria-modal="true"
        >
            <header className="notification-panel__header">
                <h2>Notifications</h2>

                <button
                    type="button"
                    onClick={onClose}
                    aria-label="Close notifications"
                >
                    ×
                </button>
            </header>

            <div className="notification-panel__actions">
                <button
                    type="button"
                    onClick={onMarkAllRead}
                    disabled={!visibleItems.some((item) => !item.read)}
                >
                    Mark all as read
                </button>

                <button
                    type="button"
                    onClick={onClear}
                    disabled={items.length === 0}
                >
                    Clear all
                </button>
            </div>

            {visibleItems.length === 0 ? (
                <p className="notification-panel__empty">
                    You're all caught up. No notifications.
                </p>
            ) : (
                <div className="notification-panel__list">
                    {visibleItems.map((item) => (
                        <NotificationItemRow
                            key={item.id}
                            item={item}
                            onSelect={handleSelect}
                        />
                    ))}
                </div>
            )}
        </section>
    );
};

export default NotificationPanel;
