import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { NotificationBell } from './NotificationBell';
import type { NotificationItem } from './NotificationItemRow';

const sampleItems: NotificationItem[] = [
    {
        id: 'notification-1',
        status: 'SUCCESS',
        typeLabel: 'Payment received',
        transactionId: 'transaction-123456',
        transactionIdShort: 'txn-123456',
        amountLabel: '₹1,500.00',
        timeIso: '2026-12-05T10:00:00.000Z',
        timeLabel: '10:00 AM',
        read: false,
    },
];

const defaultProps = {
    items: sampleItems,
    unreadCount: 1,
    onMarkAllRead: vi.fn(),
    onMarkRead: vi.fn(),
    onClear: vi.fn(),
    onItemSelect: vi.fn(),
};

describe('NotificationBell', () => {
    it('renders the notification button with its unread count', () => {
        render(<NotificationBell {...defaultProps} />);

        expect(
            screen.getByRole('button', {
                name: 'Notifications, 1 unread',
            }),
        ).toBeInTheDocument();
    });

    it('starts with the notification panel closed', () => {
        render(<NotificationBell {...defaultProps} />);

        expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });

    it('opens the notification panel when clicked', () => {
        render(<NotificationBell {...defaultProps} />);

        fireEvent.click(
            screen.getByRole('button', {
                name: 'Notifications, 1 unread',
            }),
        );

        expect(screen.getByRole('dialog')).toBeInTheDocument();
    });

    it('updates the expanded state when opened', () => {
        render(<NotificationBell {...defaultProps} />);

        const trigger = screen.getByRole('button', {
            name: 'Notifications, 1 unread',
        });

        fireEvent.click(trigger);

        expect(trigger).toHaveAttribute('aria-expanded', 'true');
    });

    it('closes the panel with Escape and restores focus to the trigger', () => {
        render(<NotificationBell {...defaultProps} />);

        const trigger = screen.getByRole('button', {
            name: 'Notifications, 1 unread',
        });

        fireEvent.click(trigger);
        expect(screen.getByRole('dialog')).toBeInTheDocument();

        fireEvent.keyDown(document, { key: 'Escape' });

        expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
        expect(trigger).toHaveFocus();
    });

    it('closes the panel when clicking outside', () => {
        render(<NotificationBell {...defaultProps} />);

        fireEvent.click(
            screen.getByRole('button', {
                name: 'Notifications, 1 unread',
            }),
        );

        expect(screen.getByRole('dialog')).toBeInTheDocument();

        fireEvent.pointerDown(document.body);

        expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });

    it('can close and reopen the panel using the trigger', () => {
        render(<NotificationBell {...defaultProps} />);

        const trigger = screen.getByRole('button', {
            name: 'Notifications, 1 unread',
        });

        fireEvent.click(trigger);
        expect(screen.getByRole('dialog')).toBeInTheDocument();

        fireEvent.click(trigger);
        expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
});
