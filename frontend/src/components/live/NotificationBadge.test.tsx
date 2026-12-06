import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { NotificationBadge } from './NotificationBadge';

describe('NotificationBadge', () => {
    it('does not render when count is zero', () => {
        const { container } = render(<NotificationBadge count={0} />);
        expect(container.firstChild).toBeNull();
    });

    it('does not render when count is negative', () => {
        const { container } = render(<NotificationBadge count={-1} />);
        expect(container.firstChild).toBeNull();
    });

    it('displays the exact count below the maximum', () => {
        render(<NotificationBadge count={7} />);
        expect(screen.getByText('7')).toBeInTheDocument();
    });

    it('displays 99 at the default maximum', () => {
        render(<NotificationBadge count={99} />);
        expect(screen.getByText('99')).toBeInTheDocument();
    });

    it('displays 99+ above the default maximum', () => {
        render(<NotificationBadge count={120} />);
        expect(screen.getByText('99+')).toBeInTheDocument();
    });

    it('supports a custom maximum', () => {
        render(<NotificationBadge count={15} max={9} />);
        expect(screen.getByText('9+')).toBeInTheDocument();
    });

    it('provides an accessible unread count label', () => {
        render(<NotificationBadge count={5} />);
        expect(
            screen.getByLabelText('5 unread notifications'),
        ).toBeInTheDocument();
    });
});
