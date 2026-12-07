import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { NewItemsBanner } from './NewItemsBanner';

describe('NewItemsBanner', () => {
    it('renders the singular message for one new item', () => {
        render(
            <NewItemsBanner
                count={1}
                onRefresh={vi.fn()}
                onDismiss={vi.fn()}
            />,
        );

        expect(screen.getByText('1 new item available')).toBeInTheDocument();
    });

    it('renders the plural message for multiple new items', () => {
        render(
            <NewItemsBanner
                count={5}
                onRefresh={vi.fn()}
                onDismiss={vi.fn()}
            />,
        );

        expect(screen.getByText('5 new items available')).toBeInTheDocument();
    });

    it('supports a custom noun', () => {
        render(
            <NewItemsBanner
                count={3}
                noun="transaction"
                onRefresh={vi.fn()}
                onDismiss={vi.fn()}
            />,
        );

        expect(
            screen.getByText('3 new transactions available'),
        ).toBeInTheDocument();
    });

    it('does not render when the count is zero', () => {
        const { container } = render(
            <NewItemsBanner
                count={0}
                onRefresh={vi.fn()}
                onDismiss={vi.fn()}
            />,
        );

        expect(container.firstChild).toBeNull();
    });

    it('calls onRefresh when Refresh is clicked', () => {
        const onRefresh = vi.fn();

        render(
            <NewItemsBanner
                count={2}
                onRefresh={onRefresh}
                onDismiss={vi.fn()}
            />,
        );

        fireEvent.click(screen.getByRole('button', { name: 'Refresh' }));

        expect(onRefresh).toHaveBeenCalledTimes(1);
    });

    it('calls onDismiss when Dismiss is clicked', () => {
        const onDismiss = vi.fn();

        render(
            <NewItemsBanner
                count={2}
                onRefresh={vi.fn()}
                onDismiss={onDismiss}
            />,
        );

        fireEvent.click(
            screen.getByRole('button', {
                name: 'Dismiss new items notification',
            }),
        );

        expect(onDismiss).toHaveBeenCalledTimes(1);
    });

    it('shows refreshing text and disables actions while busy', () => {
        render(
            <NewItemsBanner
                count={2}
                busy
                onRefresh={vi.fn()}
                onDismiss={vi.fn()}
            />,
        );

        expect(
            screen.getByRole('button', { name: 'Refreshing…' }),
        ).toBeDisabled();

        expect(
            screen.getByRole('button', {
                name: 'Dismiss new items notification',
            }),
        ).toBeDisabled();
    });

    it('exposes the banner as a polite status announcement', () => {
        render(
            <NewItemsBanner
                count={2}
                onRefresh={vi.fn()}
                onDismiss={vi.fn()}
            />,
        );

        const banner = screen.getByRole('status');

        expect(banner).toHaveAttribute('aria-live', 'polite');
        expect(banner).toHaveAttribute('aria-atomic', 'true');
    });

    it('exposes the busy state accessibly', () => {
        render(
            <NewItemsBanner
                count={2}
                busy
                onRefresh={vi.fn()}
                onDismiss={vi.fn()}
            />,
        );

        expect(screen.getByRole('status')).toHaveAttribute(
            'aria-busy',
            'true',
        );
    });
});
