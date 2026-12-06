import React, { useEffect, useRef, useState } from 'react';
import { NotificationBadge } from './NotificationBadge';
import { NotificationPanel } from './NotificationPanel';
import type { NotificationItem } from './NotificationItemRow';
import './NotificationBell.css';

export interface NotificationBellProps {
    items: NotificationItem[];
    unreadCount: number;
    onMarkAllRead: () => void;
    onMarkRead: (id: string) => void;
    onClear: () => void;
    onItemSelect?: (item: NotificationItem) => void;
    maxItems?: number;
}

export const NotificationBell: React.FC<NotificationBellProps> = ({
    items,
    unreadCount,
    onMarkAllRead,
    onMarkRead,
    onClear,
    onItemSelect,
    maxItems = 50,
}) => {
    const [open, setOpen] = useState(false);
    const containerRef = useRef<HTMLDivElement>(null);
    const triggerRef = useRef<HTMLButtonElement>(null);

    const closePanel = () => {
        setOpen(false);
        triggerRef.current?.focus();
    };

    useEffect(() => {
        if (!open) return;

        const handlePointerDown = (event: PointerEvent) => {
            if (
                event.target instanceof Node &&
                !containerRef.current?.contains(event.target)
            ) {
                setOpen(false);
            }
        };

        const handleKeyDown = (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                closePanel();
            }
        };

        document.addEventListener('pointerdown', handlePointerDown);
        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('pointerdown', handlePointerDown);
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [open]);

    return (
        <div className="notification-bell" ref={containerRef}>
            <button
                ref={triggerRef}
                type="button"
                className="notification-bell__trigger"
                aria-label={`Notifications, ${unreadCount} unread`}
                aria-expanded={open}
                aria-haspopup="dialog"
                onClick={() => setOpen((current) => !current)}
            >
                <span aria-hidden="true">🔔</span>
                <NotificationBadge count={unreadCount} />
            </button>

            {open && (
                <NotificationPanel
                    items={items}
                    onMarkAllRead={onMarkAllRead}
                    onMarkRead={onMarkRead}
                    onClear={onClear}
                    onItemSelect={onItemSelect}
                    maxItems={maxItems}
                    onClose={closePanel}
                />
            )}
        </div>
    );
};

export default NotificationBell;
