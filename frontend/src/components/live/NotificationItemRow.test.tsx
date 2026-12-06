import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import {
    NotificationItemRow,
    type NotificationItem,
} from './NotificationItemRow';

const sampleItem: NotificationItem = {
    id: 'n-1',
    status: 'SUCCESS',
    typeLabel: 'Payment received',
    transactionId: 'transaction-123456',
    transactionIdShort: 'txn-123456',
    amountLabel: '₹2,500.00',
    timeIso: '2026-12-05T10:30:00Z',
    timeLabel: '10:30 AM',
    read: false,
};

describe('NotificationItemRow', () => {
    it('displays the notification status', () => {
        render(<NotificationItemRow item={sampleItem} onSelect={vi.fn()} />);
        expect(screen.getByText('Success')).toBeInTheDocument();
    });

    it('displays type, transaction ID and supplied amount', () => {
        render(<NotificationItemRow item={sampleItem} onSelect={vi.fn()} />);

        expect(screen.getByText('Payment received')).toBeInTheDocument();
        expect(screen.getByText('Transaction: txn-123456')).toBeInTheDocument();
        expect(screen.getByText('₹2,500.00')).toBeInTheDocument();
    });

    it('uses the supplied ISO date on the time element', () => {
        render(<NotificationItemRow item={sampleItem} onSelect={vi.fn()} />);

        expect(screen.getByText('10:30 AM')).toHaveAttribute(
            'dateTime',
            '2026-12-05T10:30:00Z',
        );
    });

    it('displays failed status correctly', () => {
        render(
            <NotificationItemRow
                item={{ ...sampleItem, status: 'FAILED' }}
                onSelect={vi.fn()}
            />,
        );

        expect(screen.getByText('Failed')).toBeInTheDocument();
    });

    it('displays rolled back status correctly', () => {
        render(
            <NotificationItemRow
                item={{ ...sampleItem, status: 'ROLLED_BACK' }}
                onSelect={vi.fn()}
            />,
        );

        expect(screen.getByText('Rolled back')).toBeInTheDocument();
    });

    it('applies unread styling', () => {
        render(<NotificationItemRow item={sampleItem} onSelect={vi.fn()} />);

        expect(screen.getByRole('button')).toHaveClass(
            'notification-item--unread',
        );
    });

    it('applies read styling', () => {
        render(
            <NotificationItemRow
                item={{ ...sampleItem, read: true }}
                onSelect={vi.fn()}
            />,
        );

        expect(screen.getByRole('button')).toHaveClass(
            'notification-item--read',
        );
    });

    it('calls onSelect with the selected notification', () => {
        const onSelect = vi.fn();

        render(<NotificationItemRow item={sampleItem} onSelect={onSelect} />);
        fireEvent.click(screen.getByRole('button'));

        expect(onSelect).toHaveBeenCalledWith(sampleItem);
    });
});
