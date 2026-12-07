
import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { StatCard } from './StatCard';

describe('StatCard', () => {
    it('renders the title and value', () => {
        render(<StatCard title="Total Revenue" value="₹25,000" />);

        expect(screen.getByText('Total Revenue')).toBeInTheDocument();
        expect(screen.getByText('₹25,000')).toBeInTheDocument();
    });

    it('renders the trend indicator', () => {
        render(
            <StatCard
                title="Revenue"
                value="₹25,000"
                changePercent="12.5"
            />
        );

        expect(screen.getByText('+12.5%')).toBeInTheDocument();
    });

    it('renders the compact variant', () => {
        const { container } = render(
            <StatCard
                title="Customers"
                value={120}
                variant="compact"
            />
        );

        expect(container.querySelector('.stat-card--compact')).toBeInTheDocument();
    });

    it('renders the breakdown variant', () => {
        render(
            <StatCard
                title="Transactions"
                value={100}
                variant="breakdown"
                breakdown={[
                    { label: 'Successful', value: 90 },
                    { label: 'Failed', value: 10 },
                ]}
            />
        );

        expect(screen.getByText('Successful')).toBeInTheDocument();
        expect(screen.getByText('Failed')).toBeInTheDocument();
    });

    it('shows loading state', () => {
        render(
            <StatCard
                title="Revenue"
                value={0}
                loading
            />
        );

        expect(screen.getByText('Loading Revenue...')).toBeInTheDocument();
    });

    it('shows error state', () => {
        render(
            <StatCard
                title="Revenue"
                value={0}
                error
            />
        );

        expect(
            screen.getByText('Unable to load this information.')
        ).toBeInTheDocument();
    });

    it('shows refreshing status', () => {
        render(
            <StatCard
                title="Revenue"
                value="₹25,000"
                refreshing
            />
        );

        expect(screen.getByText('Updating...')).toBeInTheDocument();
    });
});
