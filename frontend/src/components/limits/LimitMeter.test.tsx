import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { LimitMeter } from './LimitMeter';

const defaultProps = {
    label: 'Monthly billing',
    usedLabel: '?8,000',
    limitLabel: '?10,000',
    remainingLabel: '?2,000',
    percentLabel: '80%',
    percentValue: '80',
    status: 'WARNING' as const,
    enforced: true,
    periodLabel: 'This month',
};

describe('LimitMeter', () => {
    it('renders the supplied limit information', () => {
        render(<LimitMeter {...defaultProps} />);

        expect(screen.getByText('Monthly billing')).toBeInTheDocument();
        expect(screen.getByText('Used: ?8,000')).toBeInTheDocument();
        expect(screen.getByText('Limit: ?10,000')).toBeInTheDocument();
        expect(screen.getByText('Remaining: ?2,000')).toBeInTheDocument();
        expect(screen.getByText('Warning')).toBeInTheDocument();
    });

    it('passes the supplied percentage to the CSS variable', () => {
        const { container } = render(
            <LimitMeter {...defaultProps} percentValue="111.11" />
        );

        expect(
            container.querySelector('.limit-meter__fill')
        ).toHaveStyle({ '--limit-p': '111.11' });
    });

    it('shows usage unavailable for an invalid percentage', () => {
        const { container } = render(
            <LimitMeter {...defaultProps} percentValue="12.345" />
        );

        expect(screen.getByText('Usage unavailable')).toBeInTheDocument();
        expect(container.querySelector('.limit-meter__fill')).toBeNull();
    });

    it('shows the blocking override without changing the underlying status class', () => {
        const { container } = render(
            <LimitMeter {...defaultProps} blocking />
        );

        expect(screen.getByText('Limit reached')).toBeInTheDocument();
        expect(screen.getByText('Charges blocked')).toBeInTheDocument();
        expect(container.querySelector('.limit-meter--warning')).not.toBeNull();
    });

    it('renders the loading skeleton and busy state', () => {
        render(<LimitMeter {...defaultProps} loading />);

        expect(document.querySelector('.limit-meter[aria-busy="true"]')).not.toBeNull();
        expect(document.querySelector('.limit-meter--skeleton')).not.toBeNull();
    });

    it('announces refreshing without hiding the current content', () => {
        render(<LimitMeter {...defaultProps} refreshing />);

        expect(screen.getByText('Updating')).toBeInTheDocument();
        expect(screen.getByText('Monthly billing')).toBeInTheDocument();
    });

    it('uses a labelled group for accessibility', () => {
        render(<LimitMeter {...defaultProps} />);

        expect(
            screen.getByRole('group', { name: 'Monthly billing' })
        ).toBeInTheDocument();
    });
});
