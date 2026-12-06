import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { LimitNotice } from './LimitNotice';

describe('LimitNotice', () => {
    it.each([
        ['info', 'status'],
        ['warning', 'status'],
        ['blocked', 'alert'],
        ['declined', 'alert'],
    ] as const)('renders %s with the correct role', (variant, role) => {
        render(
            <LimitNotice
                variant={variant}
                title="Billing limit"
                message="Your usage is approaching the limit."
            />
        );

        expect(screen.getByRole(role)).toBeInTheDocument();
        expect(screen.getByText('Billing limit')).toBeInTheDocument();
    });

    it('does not add an announcement role when announce is false', () => {
        const { container } = render(
            <LimitNotice
                variant="warning"
                title="Billing limit"
                message="Please review your usage."
                announce={false}
            />
        );

        expect(container.querySelector('[role="status"]')).toBeNull();
        expect(container.querySelector('[role="alert"]')).toBeNull();
    });

    it('calls the action when its button is clicked', () => {
        const onAction = vi.fn();

        render(
            <LimitNotice
                variant="blocked"
                title="Charges blocked"
                message="The limit has been reached."
                actionLabel="View limits"
                onAction={onAction}
            />
        );

        fireEvent.click(screen.getByRole('button', { name: 'View limits' }));

        expect(onAction).toHaveBeenCalledTimes(1);
    });

    it('does not render an action without both action props', () => {
        render(
            <LimitNotice
                variant="info"
                title="Information"
                message="No action is available."
                actionLabel="View limits"
            />
        );

        expect(screen.queryByRole('button')).toBeNull();
    });

    it('keeps long messages readable in the DOM', () => {
        const message = 'Usage information '.repeat(30);

        render(
            <LimitNotice
                variant="warning"
                title="Long notice"
                message={message}
            />
        );

expect(
    document.querySelector('.limit-notice__message')?.textContent
).toBe(message);
    });
});
