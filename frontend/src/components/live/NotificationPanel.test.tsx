import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import {
    NotificationPanel,
    type NotificationPanelProps,
} from './NotificationPanel';
import type { NotificationItem } from './NotificationItemRow';

const sampleItems: NotificationItem[] = [
    {
        id: 'n-1',
        status: 'SUCCESS',
        typeLabel: 'Payment received',
        transactionId: 'transaction-123',
        transactionIdShort: 'txn-123',
        amountLabel: '₹2,500.00',
        timeIso: '2026-12-05T10:30:00Z',
        timeLabel: '10:30 AM',
        read: false,
    },
    {
        id: 'n-2',
        status: 'FAILED',
        typeLabel: 'Payment failed',
        transactionId: 'transaction-456',
        transactionIdShort: 'txn-456',
        amountLabel: '₹500.00',
        timeIso: '2026-12-05T10:35:00Z',
        timeLabel: '10:35 AM',
        read: true,
    },
];

const createProps = (
    overrides: Partial<NotificationPanelProps> = {},
): NotificationPanelProps => ({
    items: sampleItems,
    onMarkAllRead: vi.fn(),
    onMarkRead: vi.fn(),
    onClear: vi.fn(),
    onItemSelect: vi.fn(),
    onClose: vi.fn(),
    ...overrides,
});

describe('NotificationPanel', () => {
    it('renders the notifications dialog', () => {
        render(<NotificationPanel {...createProps()} />);

        expect(
            screen.getByRole('dialog', { name: 'Notifications' }),
        ).toBeInTheDocument();
    });

    it('displays notification items', () => {
        render(<NotificationPanel {...createProps()} />);

        expect(screen.getByText('Payment received')).toBeInTheDocument();
        expect(screen.getByText('Payment failed')).toBeInTheDocument();
    });

    it('shows an empty state when there are no notifications', () => {
        render(
            <NotificationPanel
                {...createProps({ items: [] })}
            />,
        );

        expect(
            screen.getByText("You're all caught up. No notifications."),
        ).toBeInTheDocument();
    });

    it('calls onMarkAllRead when requested', () => {
        const props = createProps();
        render(<NotificationPanel {...props} />);

        fireEvent.click(screen.getByRole('button', { name: 'Mark all as read' }));

        expect(props.onMarkAllRead).toHaveBeenCalledTimes(1);
    });

    it('calls onClear when Clear all is clicked', () => {
        const props = createProps();
        render(<NotificationPanel {...props} />);

        fireEvent.click(screen.getByRole('button', { name: 'Clear all' }));

        expect(props.onClear).toHaveBeenCalledTimes(1);
    });

    it('disables Clear all when the list is empty', () => {
        render(
            <NotificationPanel
                {...createProps({ items: [] })}
            />,
        );

        expect(
            screen.getByRole('button', { name: 'Clear all' }),
        ).toBeDisabled();
    });

    it('marks an unread item as read when selected', () => {
        const props = createProps();
        render(<NotificationPanel {...props} />);

        fireEvent.click(
            screen.getByRole('button', { name: /Success: Payment received/ }),
        );

        expect(props.onMarkRead).toHaveBeenCalledWith('n-1');
        expect(props.onItemSelect).toHaveBeenCalledWith(sampleItems[0]);
        expect(props.onClose).toHaveBeenCalledTimes(1);
    });

    it('does not mark an already-read item as read again', () => {
        const props = createProps();
        render(<NotificationPanel {...props} />);

        fireEvent.click(
            screen.getByRole('button', { name: /Failed: Payment failed/ }),
        );

        expect(props.onMarkRead).not.toHaveBeenCalled();
        expect(props.onClose).toHaveBeenCalledTimes(1);
    });

    it('limits the number of displayed items', () => {
        render(
            <NotificationPanel
                {...createProps({ maxItems: 1 })}
            />,
        );

        expect(screen.getByText('Payment received')).toBeInTheDocument();
        expect(screen.queryByText('Payment failed')).not.toBeInTheDocument();
    });

    it('calls onClose when the close button is clicked', () => {
        const props = createProps();
        render(<NotificationPanel {...props} />);

        fireEvent.click(
            screen.getByRole('button', { name: 'Close notifications' }),
        );

        expect(props.onClose).toHaveBeenCalledTimes(1);
    });
});
