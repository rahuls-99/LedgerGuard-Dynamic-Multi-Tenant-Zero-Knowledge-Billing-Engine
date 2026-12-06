import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { LiveIndicator } from './LiveIndicator';
import type { LiveState } from './liveStateModel';

describe('LiveIndicator', () => {
    const states: { state: LiveState; label: string }[] = [
        { state: 'live', label: 'Live' },
        { state: 'connecting', label: 'Connecting' },
        { state: 'reconnecting', label: 'Reconnecting' },
        { state: 'paused', label: 'Paused' },
        { state: 'offline', label: 'Offline' },
        { state: 'limited', label: 'Limited' },
        { state: 'unauthorized', label: 'Signed out' },
        { state: 'failed', label: 'Unavailable' },
        { state: 'disabled', label: 'Off' },
    ];

    it.each(states)('displays the $label state', ({ state, label }) => {
        render(<LiveIndicator state={state} />);
        expect(screen.getByText(label)).toBeInTheDocument();
    });

    it('displays the full description in full variant', () => {
        render(<LiveIndicator state="live" variant="full" />);

        expect(
            screen.getByText(
                'Live updates are active. Numbers update automatically.',
            ),
        ).toBeInTheDocument();
    });

    it('displays the last event label', () => {
        render(
            <LiveIndicator
                state="live"
                lastEventLabel="10:15:30 UTC"
            />,
        );

        expect(screen.getByText('Last update: 10:15:30 UTC')).toBeInTheDocument();
    });

    it('displays reconnecting attempt number', () => {
        render(<LiveIndicator state="reconnecting" attempt={3} />);

        expect(screen.getByText('Reconnecting (attempt 3)')).toBeInTheDocument();
    });

    it.each(['failed', 'limited', 'paused'] as LiveState[])(
        'shows retry button for %s state when callback exists',
        (state) => {
            render(<LiveIndicator state={state} onRetry={vi.fn()} />);

            expect(
                screen.getByRole('button', { name: 'Try again' }),
            ).toBeInTheDocument();
        },
    );

    it.each([
        'live',
        'connecting',
        'reconnecting',
        'offline',
        'unauthorized',
        'disabled',
    ] as LiveState[])(
        'does not show retry button for %s state',
        (state) => {
            render(<LiveIndicator state={state} onRetry={vi.fn()} />);

            expect(
                screen.queryByRole('button', { name: 'Try again' }),
            ).not.toBeInTheDocument();
        },
    );

    it('calls onRetry when retry button is clicked', () => {
        const onRetry = vi.fn();

        render(<LiveIndicator state="failed" onRetry={onRetry} />);

        fireEvent.click(screen.getByRole('button', { name: 'Try again' }));

        expect(onRetry).toHaveBeenCalledTimes(1);
    });

    it('toggles the accessible details panel', () => {
        render(<LiveIndicator state="offline" />);

        const trigger = screen.getByRole('button', {
            name: /Offline/,
        });

        fireEvent.click(trigger);

        expect(trigger).toHaveAttribute('aria-expanded', 'true');
        expect(screen.getByRole('status')).toBeInTheDocument();
    });
});
    it('closes the details panel when Escape is pressed', () => {
        render(<LiveIndicator state="offline" />);

        const trigger = screen.getByRole('button', {
            name: /Offline/,
        });

        fireEvent.click(trigger);

        expect(trigger).toHaveAttribute('aria-expanded', 'true');

        fireEvent.keyDown(document, { key: 'Escape' });

        expect(trigger).toHaveAttribute('aria-expanded', 'false');
        expect(screen.queryByRole('status')).not.toBeInTheDocument();
    });
